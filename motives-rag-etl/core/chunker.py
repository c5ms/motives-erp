from typing import List
from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter
from config.settings import settings
from utils.logger import get_logger

logger = get_logger()

class TextChunker:
    """
    切肉师傅：
    把一整篇文档，按逻辑剁成一小块一小块的肉丁（Chunk）。
    """
    
    def __init__(self, chunk_size: int = settings.CHUNK_SIZE, chunk_overlap: int = settings.CHUNK_OVERLAP):
        # 递归切分，先找大段落，再找句子，尽量不把一句话切断
        self.splitter = RecursiveCharacterTextSplitter(
            chunk_size=chunk_size,
            chunk_overlap=chunk_overlap,
            # 分隔符优先级：双换行 > 单换行 > 句号 > 感叹号 > 问号 > 空格 > 字符
            separators=["\n\n", "\n", "。", "！", "？", " ", ""]
        )
        
    def split_documents(self, documents: List[Document]) -> List[Document]:
        """
        开始切肉。
        :param documents: 原始文档列表
        :return: 切好的小块块列表
        """
        if not documents:
            return []
            
        try:
            chunks = self.splitter.split_documents(documents)
            # logger.debug(f"把 {len(documents)} 篇文档切成了 {len(chunks)} 小块。")
            return chunks
        except Exception as e:
            logger.error(f"切分的时候刀滑了: {e}")
            return []
