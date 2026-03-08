from pydantic_settings import BaseSettings
from typing import List, Set
from pathlib import Path

class Settings(BaseSettings):
    """
    这里是咱们项目的总指挥部，所有的参数都在这里调。
    """
    
    # 咱家项目的根目录，别乱动
    PROJECT_ROOT: Path = Path(__file__).parent.parent
    
    # 数据源：你要搞哪里的文件？
    # 默认放 ./data/docs 文件夹里，你要是有别的盘，自己改这个路径
    DOCS_ROOT_DIR: Path = Path("./data/docs")
    
    # 向量库：存这里
    # 就在本地生成一个 chroma_db 文件夹，这就是你的“知识库”
    CHROMA_PERSIST_DIRECTORY: Path = Path("./data/chroma_db")
    # 集合名字，随便起，别太怪就行
    COLLECTION_NAME: str = "company_documents"
    
    # 向量模型：把文字变成数字的神器
    # 用的是 BGE-small-zh-v1.5，这玩意儿处理中文贼溜，而且小巧，普通电脑都能跑
    EMBEDDING_MODEL_NAME: str = "BAAI/bge-small-zh-v1.5"
    # 设备：cpu 就够用，你要是有显卡想飙车，可以改成 "cuda"
    EMBEDDING_DEVICE: str = "cpu" 
    
    # 切分策略：文章太长得切开
    # 500字一段，前后重叠50字，这样上下文才连贯
    CHUNK_SIZE: int = 500
    CHUNK_OVERLAP: int = 50
    
    # 支持的文件格式：啥都能吃
    # 纯文本类的
    TEXT_EXTENSIONS: Set[str] = {
        ".txt", ".md", ".json", ".log", 
        ".py", ".java", ".c", ".cpp", ".h", ".js", ".ts", ".html", ".css", ".sql", ".xml", ".yaml", ".yml"
    }
    # 办公文档类的（Office全家桶 + PDF）
    DOC_EXTENSIONS: Set[str] = {
        ".pdf", 
        ".docx", ".doc", 
        ".xlsx", ".xls", ".csv", 
        ".pptx", ".ppt"
    }
    
    @property
    def SUPPORTED_EXTENSIONS(self) -> Set[str]:
        # 把上面俩合起来，就是咱们支持的所有格式
        return self.TEXT_EXTENSIONS | self.DOC_EXTENSIONS

    class Config:
        # 也可以在 .env 文件里改配置，不用动代码
        env_file = ".env"
        env_file_encoding = "utf-8"

settings = Settings()
