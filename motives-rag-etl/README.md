# Motives RAG ETL - 企业级文档知识库构建工具

嘿，欢迎使用 **Motives RAG ETL**！这是一个帮你把公司里那堆乱七八糟的文档（Word、Excel、PPT、PDF、TXT...）自动整理好，塞进向量数据库的神器。搞定之后，你接个大模型（比如 DeepSeek、Llama3），就能直接问它“公司的报销流程是啥？”这种问题了。

## 它能干啥？

*   **全自动扫楼**：给个文件夹路径，它自己顺藤摸瓜，把里面的文件都找出来。
*   **不挑食**：
    *   **办公文档**：PDF, Word (.docx, .doc), Excel (.xlsx, .xls, .csv), PPT (.pptx, .ppt)
    *   **纯文本**：TXT, Markdown (.md), JSON, LOG
    *   **代码文件**：Python, Java, C++, JS, SQL, HTML 等等
*   **断点续传**：跑一半停了？没事，下次接着跑，处理过的文件它都记着呢，不费二遍事。
*   **纯本地运行**：不需要联网，不需要买云服务，安全放心。
*   **抗造**：遇到坏文件、权限不够的文件，它会自动跳过，不会直接报错罢工。

## 准备工作

你的电脑得装了 Python 3.10 以上版本。推荐用 `uv` 来管理环境（这玩意儿快得很），没有的话用 `pip` 也行。

### 安装依赖

**方法一：用 uv（推荐）**
```bash
uv sync
```

**方法二：用 pip**
```bash
pip install -r requirements.txt
```

### 配置

把 `.env.example` 复制一份，改名叫 `.env`。
里面有个 `DOCS_ROOT_DIR`，把它改成你存放文档的文件夹路径。

```bash
cp .env.example .env
```

## 怎么用？

### 1. 开始处理文档

直接运行这个命令，它就开干了：

```bash
python main.py run
```

如果你想临时换个文件夹扫：

```bash
python main.py run --docs-dir /你的/文档/路径
```

### 2. 重头再来

如果你想把现在的知识库清空，重新跑一遍：

```bash
python main.py run --rebuild
```

### 3. 查看状态

想看看现在库里存了多少东西了？

```bash
python main.py stats
```

### 4. 删库跑路（清空）

```bash
python main.py clear
```

## 项目结构（给开发看的）

*   `config/`: 所有的配置都在这，`settings.py` 里我都写了中文注释，一看就懂。
*   `core/`: 核心代码。
    *   `crawler.py`: 负责扫描文件的侦察兵。
    *   `loader.py`: 负责读取各种格式文件的翻译官。
    *   `chunker.py`: 负责把文章切成小块的切肉师傅。
    *   `embedding.py`: 负责把文字变向量的模型工厂。
    *   `vectorstore.py`: 负责存取数据的仓库管理员。
    *   `state_manager.py`: 负责记账的小本本（断点续传全靠它）。
*   `data/`: 数据默认都存这。
    *   `docs/`: 放文档的地方。
    *   `chroma_db/`: 向量数据库本体。
    *   `etl_state.json`: 进度记录文件。

## 常见问题

**Q: 第一次运行为什么这么慢？**
A: 因为它要下载那个 BGE 向量模型（大概几百兆），下载完以后就快了。

**Q: 支持 OCR 吗？**
A: 目前主要处理可提取文本的 PDF。如果是纯图片的 PDF，需要安装 `unstructured[pdf]` 的额外依赖（tesseract 等），稍微麻烦点，默认没开。

**Q: 我加了新文件怎么办？**
A: 再运行一遍 `python main.py run` 就行，它会自动发现新文件并处理，旧文件直接跳过。
