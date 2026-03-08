import typer
from pathlib import Path
from config.settings import settings
from utils.logger import get_logger
from core.crawler import FileCrawler
from core.loader import SafeLoader
from core.chunker import TextChunker
from core.vectorstore import VectorStoreManager
from core.state_manager import StateManager

app = typer.Typer()
logger = get_logger()

@app.command()
def run(
    docs_dir: Path = typer.Option(
        settings.DOCS_ROOT_DIR, 
        "--docs-dir", "-d", 
        help="指定要扫描的文档目录"
    ),
    rebuild: bool = typer.Option(
        False, 
        "--rebuild", "-r", 
        help="强制清空知识库，重头开始"
    )
):
    """
    主程序：一键把文档变成知识库。
    流程：扫描 -> 加载 -> 切块 -> 向量化 -> 存库
    """
    logger.info(f"🚀 启动 ETL 引擎，目标目录: {docs_dir}")
    
    # 1. 初始化各路神仙
    state_manager = StateManager()
    
    # 如果是强制重建，先把账本撕了
    if rebuild:
        logger.warning("收到重头开始的指令，正在清空历史记录...")
        state_manager.clear()
        VectorStoreManager().clear()
        
    crawler = FileCrawler(docs_dir, state_manager)
    loader = SafeLoader()
    chunker = TextChunker()
    vector_store_manager = VectorStoreManager()
    
    # 2. 开始扫描
    # list() 会一次性把生成器跑完，为了断点续传，我们最好随跑随取
    # 但为了显示进度条，或者统计总数，这里先扫一遍路径也行，反正路径列表占不了多少内存
    logger.info("正在扫描目录，看看有多少新货...")
    file_paths = list(crawler.crawl())
    
    if not file_paths:
        logger.warning("没发现新文件，收工回家！")
        return

    logger.info(f"🧐 发现了 {len(file_paths)} 个新文件，准备开干！")
    
    total_docs = 0
    total_chunks = 0
    failed_files = []

    # 3. 批处理循环
    # 咱们凑够一波再存，效率高
    BATCH_THRESHOLD = 50 # 凑够50个切片存一次
    
    current_batch_chunks = []
    current_batch_files = [] # 记录这一批里有哪些文件
    
    for i, file_path in enumerate(file_paths):
        logger.info(f"[{i+1}/{len(file_paths)}] 正在处理: {file_path.name}")
        
        # 加载
        docs = loader.load_file(file_path)
        if not docs:
            failed_files.append(str(file_path))
            continue
            
        # 切分
        chunks = chunker.split_documents(docs)
        if not chunks:
            # 可能是个空文件或者没切出来东西，也算处理过了吧
            state_manager.mark_processed(file_path)
            continue
            
        current_batch_chunks.extend(chunks)
        current_batch_files.append(file_path)
        
        total_docs += 1
        
        # 4. 存库（凑够一波或者最后一个了）
        if len(current_batch_chunks) >= BATCH_THRESHOLD or i == len(file_paths) - 1:
            try:
                vector_store_manager.add_documents(current_batch_chunks)
                total_chunks += len(current_batch_chunks)
                
                # 存成功了，赶紧记账
                for fp in current_batch_files:
                    state_manager.mark_processed(fp)
                state_manager.save()
                
                # 清空暂存区
                current_batch_chunks = []
                current_batch_files = []
                
            except Exception as e:
                logger.error(f"这一批存库失败了: {e}")
                # 失败了就不记账，下次还能扫到

    # 5. 收尾总结
    logger.success("🎉 ETL 任务搞定！")
    logger.info(f"处理文件数: {total_docs}/{len(file_paths)}")
    logger.info(f"生成知识片段: {total_chunks}")
    
    if failed_files:
        logger.warning(f"有 {len(failed_files)} 个硬骨头没啃动:")
        for f in failed_files[:10]:
            logger.warning(f" - {f}")
        if len(failed_files) > 10:
            logger.warning(f" ... 还有 {len(failed_files) - 10} 个")

@app.command()
def clear():
    """
    清空知识库。
    """
    manager = VectorStoreManager()
    state_manager = StateManager()
    
    if typer.confirm("你确定要删库跑路吗？（会清空所有向量数据和进度记录）"):
        manager.clear()
        state_manager.clear()
        logger.success("删干净了，一身轻松。")

@app.command()
def stats():
    """
    查看知识库统计信息。
    """
    manager = VectorStoreManager()
    count = manager.count()
    logger.info(f"知识库位置: {settings.CHROMA_PERSIST_DIRECTORY}")
    logger.info(f"当前库存（片段数）: {count}")

if __name__ == "__main__":
    app()
