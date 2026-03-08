from typing import List, Optional, Type
from pathlib import Path
from langchain_core.documents import Document
from langchain_community.document_loaders import (
    TextLoader,
    PyPDFLoader,
    Docx2txtLoader,
    UnstructuredExcelLoader,
    UnstructuredPowerPointLoader,
    UnstructuredFileLoader
)
from config.settings import settings
from utils.logger import get_logger

logger = get_logger()

class DocumentLoaderFactory:
    """
    文档加载器工厂：
    不管你是 Word 还是 Excel，只要进来，我都能给你配个合适的翻译官。
    """
    
    @staticmethod
    def get_loader(file_path: Path):
        """
        看人下菜碟，根据文件后缀名选加载器。
        """
        ext = file_path.suffix.lower()
        
        try:
            if ext == ".pdf":
                # PDF 这种硬骨头，得用专业的
                return PyPDFLoader(str(file_path))
            elif ext in [".docx", ".doc"]:
                # Word 文档，提取文字就行
                return Docx2txtLoader(str(file_path))
            elif ext in [".xlsx", ".xls", ".csv"]:
                # 表格类的，Unstructured 比较智能，能把表格结构尽量还原
                return UnstructuredExcelLoader(str(file_path), mode="elements")
            elif ext in [".pptx", ".ppt"]:
                # PPT 这种，里面的文本框也得抠出来
                return UnstructuredPowerPointLoader(str(file_path))
            elif ext in settings.TEXT_EXTENSIONS:
                # 纯文本，自动检测编码，防止乱码
                return TextLoader(str(file_path), autodetect_encoding=True)
            else:
                # 剩下的，死马当活马医，万能加载器上
                return UnstructuredFileLoader(str(file_path))
        except Exception as e:
            logger.error(f"给 {file_path} 配翻译官的时候出事了: {e}")
            return None

class SafeLoader:
    """
    安全加载器：
    包了一层，防止加载个破文件把整个程序搞崩了。
    """
    
    @staticmethod
    def load_file(file_path: Path) -> List[Document]:
        # 先验货，空文件或者不存在的，直接退货
        if not file_path.exists() or file_path.stat().st_size == 0:
            logger.warning(f"这文件是空的或者根本没有: {file_path}")
            return []
            
        loader = DocumentLoaderFactory.get_loader(file_path)
        if not loader:
            # 没找到合适的翻译官，算了
            return []
            
        try:
            # 开始加载
            docs = loader.load()
            # 加上点身份证信息（元数据），以后好找
            for doc in docs:
                doc.metadata["source"] = str(file_path)
                doc.metadata["filename"] = file_path.name
                doc.metadata["extension"] = file_path.suffix
            return docs
        except Exception as e:
            # 这里的异常必须接住，不能让主程序挂掉
            logger.error(f"加载 {file_path} 的时候翻车了: {e}")
            return []
