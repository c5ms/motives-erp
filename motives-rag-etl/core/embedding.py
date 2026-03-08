from langchain_huggingface import HuggingFaceEmbeddings
from config.settings import settings
from utils.logger import get_logger

logger = get_logger()

class EmbeddingModelFactory:
    """
    向量模型工厂：
    负责把人类的语言翻译成机器能懂的数字（向量）。
    """
    
    @staticmethod
    def get_embedding_model():
        """
        加载模型，这步比较慢，好在只需要加载一次。
        """
        logger.info(f"正在加载向量模型，稍等哈: {settings.EMBEDDING_MODEL_NAME} (跑在 {settings.EMBEDDING_DEVICE} 上)")
        try:
            # 用 HuggingFace 的模型，BGE-small-zh 是目前的性价比之王
            embeddings = HuggingFaceEmbeddings(
                model_name=settings.EMBEDDING_MODEL_NAME,
                model_kwargs={'device': settings.EMBEDDING_DEVICE},
                # BGE 建议把向量归一化，这样算相似度更准
                encode_kwargs={'normalize_embeddings': True} 
            )
            return embeddings
        except Exception as e:
            logger.critical(f"模型加载失败了，这可是核心部件啊: {e}")
            raise e
