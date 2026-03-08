import shutil
from pathlib import Path
from typing import List
from langchain_core.documents import Document
from langchain_chroma import Chroma
from config.settings import settings
from utils.logger import get_logger
from core.embedding import EmbeddingModelFactory

logger = get_logger()

class VectorStoreManager:
    """
    仓库管理员：
    负责把生成好的向量（数字）存进 Chroma 数据库里，
    也负责清理旧数据。
    """
    
    def __init__(self):
        # 数据库存在这个文件夹里
        self.persist_directory = str(settings.CHROMA_PERSIST_DIRECTORY)
        # 用哪个模型来生成向量
        self.embedding_function = EmbeddingModelFactory.get_embedding_model()
        # 集合名称
        self.collection_name = settings.COLLECTION_NAME
        self.vector_store = None
        
    def _init_store(self):
        """
        打开仓库门，准备干活。
        """
        if not self.vector_store:
            self.vector_store = Chroma(
                collection_name=self.collection_name,
                embedding_function=self.embedding_function,
                persist_directory=self.persist_directory,
            )

    def add_documents(self, documents: List[Document], batch_size: int = 100):
        """
        往仓库里搬货。
        :param documents: 切好块的文档
        :param batch_size: 一次搬多少箱，别把腰闪了
        """
        self._init_store()
        if not documents:
            return
            
        logger.info(f"正在往知识库里塞 {len(documents)} 个片段...")
        
        # 分批处理，防止内存爆了
        total_batches = (len(documents) + batch_size - 1) // batch_size
        
        for i in range(0, len(documents), batch_size):
            batch = documents[i : i + batch_size]
            try:
                self.vector_store.add_documents(documents=batch)
                # logger.info(f"搬完第 {i // batch_size + 1}/{total_batches} 批了")
            except Exception as e:
                logger.error(f"第 {i // batch_size + 1} 批搬运失败，这就尴尬了: {e}")
                
        logger.success(f"搞定！成功存入 {len(documents)} 个知识片段。")

    def clear(self):
        """
        清空仓库，慎用！
        """
        logger.warning(f"正在删库跑路...哦不，是清空数据库: {self.persist_directory}")
        
        try:
            # 尝试通过 API 删
            self._init_store()
            self.vector_store.delete_collection()
            self.vector_store = None # 重置
            logger.success("集合已删除。")
        except Exception as e:
            logger.warning(f"API 删除失败: {e}，准备动粗（直接删文件夹）...")
            # 暴力删除文件夹
            if Path(self.persist_directory).exists():
                shutil.rmtree(self.persist_directory)
                logger.success("文件夹删干净了。")

    def count(self) -> int:
        """
        数数现在有多少库存。
        """
        self._init_store()
        try:
            return self.vector_store._collection.count()
        except:
            return 0
