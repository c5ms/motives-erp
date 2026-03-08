import json
import os
from pathlib import Path
from typing import Dict, Set
from utils.logger import get_logger

logger = get_logger()

class StateManager:
    """
    这玩意儿就是个记账本，专门记录哪些文件咱们已经搞定了。
    如果不记录，每次重启都得重头再来一遍，那不得等到猴年马月去。
    原理很简单：把处理完的文件路径和它的修改时间存个 JSON 文件里。
    下次跑的时候，对一下暗号（路径+时间），对上了就跳过，没对上（或者文件改了）就重新搞。
    """
    
    def __init__(self, state_file_path: str = "data/etl_state.json"):
        self.state_file_path = Path(state_file_path)
        # 确保父目录存在，不然存不进去
        self.state_file_path.parent.mkdir(parents=True, exist_ok=True)
        self.processed_files: Dict[str, float] = self._load_state()
        
    def _load_state(self) -> Dict[str, float]:
        """
        把之前记的小本本拿出来看看。
        """
        if not self.state_file_path.exists():
            return {}
        try:
            with open(self.state_file_path, 'r', encoding='utf-8') as f:
                return json.load(f)
        except Exception as e:
            logger.warning(f"小本本（状态文件）坏了，可能得重头开始了: {e}")
            return {}
            
    def save(self):
        """
        赶紧把进度存盘，万一断电了呢。
        """
        try:
            with open(self.state_file_path, 'w', encoding='utf-8') as f:
                json.dump(self.processed_files, f, ensure_ascii=False, indent=2)
        except Exception as e:
            logger.error(f"保存进度失败了，这可咋整: {e}")

    def is_processed(self, file_path: Path) -> bool:
        """
        查查这文件是不是老面孔。
        如果是老面孔，而且也没整容（修改时间没变），那就跳过。
        """
        path_str = str(file_path.absolute())
        if path_str not in self.processed_files:
            return False
        
        # 还要看它有没有变心（被修改过）
        try:
            current_mtime = file_path.stat().st_mtime
            last_mtime = self.processed_files[path_str]
            # 允许一点点误差，不过通常 float 比较是没问题的
            return current_mtime <= last_mtime
        except OSError:
            # 文件要是找不着了，那就当没处理过吧
            return False

    def mark_processed(self, file_path: Path):
        """
        搞定一个，记上一笔。
        """
        try:
            path_str = str(file_path.absolute())
            self.processed_files[path_str] = file_path.stat().st_mtime
        except OSError:
            logger.warning(f"标记文件时出岔子了: {file_path}")

    def clear(self):
        """
        把账本撕了，重头再来。
        """
        self.processed_files = {}
        if self.state_file_path.exists():
            os.remove(self.state_file_path)
        logger.info("状态已清空，下次跑就是全新的开始了。")
