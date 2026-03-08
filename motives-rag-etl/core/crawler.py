import os
from pathlib import Path
from typing import Generator, List, Optional
from config.settings import settings
from utils.logger import get_logger
from core.state_manager import StateManager

logger = get_logger()

class FileCrawler:
    """
    爬虫模块：就像个不知疲倦的侦察兵，
    把指定目录下的所有犄角旮旯都翻一遍，找出我们要的文件。
    """
    
    def __init__(self, root_dir: str | Path, state_manager: Optional[StateManager] = None):
        """
        初始化侦察兵。
        :param root_dir: 侦查范围（根目录）
        :param state_manager: 记账本，如果有的话，查过的就不再查了
        """
        self.root_dir = Path(root_dir)
        self.state_manager = state_manager
        
        if not self.root_dir.exists():
            raise FileNotFoundError(f"目录找不着啊: {self.root_dir}")
        
    def crawl(self) -> Generator[Path, None, None]:
        """
        开始干活！
        这是一个生成器，找到一个就交出来一个，省内存。
        """
        logger.info(f"开始扫描目录: {self.root_dir}")
        count = 0
        skipped = 0
        
        for root, dirs, files in os.walk(self.root_dir):
            # 忽略隐藏目录（比如 .git, .idea 这种见不得光的）
            dirs[:] = [d for d in dirs if not d.startswith('.')]
            
            for file in files:
                if file.startswith('.'): # 忽略隐藏文件
                    continue
                    
                file_path = Path(root) / file
                
                try:
                    # 先看是不是我们要的格式
                    if file_path.suffix.lower() in settings.SUPPORTED_EXTENSIONS:
                        
                        # 如果有记账本，查查是不是处理过了
                        if self.state_manager and self.state_manager.is_processed(file_path):
                            # logger.debug(f"这文件熟，处理过了: {file_path.name}")
                            skipped += 1
                            continue
                            
                        yield file_path
                        count += 1
                except Exception as e:
                    logger.warning(f"这文件有点问题，跳过: {file_path} - {e}")
                    
        logger.info(f"扫描完毕！新发现 {count} 个文件，跳过 {skipped} 个老文件。")
