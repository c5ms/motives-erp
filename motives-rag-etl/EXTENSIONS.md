# Extensions Guide

## Connecting to LLM for RAG QA

To connect this vector database to an LLM (e.g., DeepSeek, Llama3, OpenAI) for question answering:

1.  **Initialize Vector Store**:
    Use the same `embedding_function` and `persist_directory`.

    ```python
    from langchain_chroma import Chroma
    from langchain_huggingface import HuggingFaceEmbeddings
    
    embeddings = HuggingFaceEmbeddings(model_name="BAAI/bge-small-zh-v1.5")
    vector_store = Chroma(
        persist_directory="./data/chroma_db",
        embedding_function=embeddings,
        collection_name="company_documents"
    )
    retriever = vector_store.as_retriever(search_kwargs={"k": 5})
    ```

2.  **Create QA Chain**:
    ```python
    from langchain.chains import RetrievalQA
    from langchain_community.llms import Ollama # Example using Ollama
    
    llm = Ollama(model="llama3")
    qa = RetrievalQA.from_chain_type(llm=llm, chain_type="stuff", retriever=retriever)
    
    response = qa.run("What is the company policy on remote work?")
    print(response)
    ```

## Adding New Document Formats

1.  Edit `config/settings.py` to add the new extension to `SUPPORTED_EXTENSIONS`.
2.  Edit `core/loader.py`:
    - Import the appropriate LangChain loader.
    - Add a case in `DocumentLoaderFactory.get_loader`.

## Incremental Updates

The current `run` command processes all files found. To implement true incremental updates:
1.  Store a hash of processed files (path + modification time) in a separate JSON/SQLite DB.
2.  In `core/crawler.py`, check against this DB before yielding.
3.  Only yield files that are new or modified.
4.  Remove vectors for deleted files (requires tracking file deletions).

## Scheduling (Cron/Task Scheduler)

Use system schedulers to run the update nightly.

**Linux/macOS (Cron):**
```bash
0 2 * * * cd /path/to/motives-rag-etl && /path/to/.venv/bin/python main.py run >> /var/log/rag_etl.log 2>&1
```

**Windows (Task Scheduler):**
Create a Basic Task that runs `python.exe main.py run` daily.
