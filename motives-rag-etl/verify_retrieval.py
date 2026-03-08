from langchain_chroma import Chroma
from core.embedding import EmbeddingModelFactory
from config.settings import settings
import sys

def verify():
    print("-" * 50)
    print("Starting Retrieval Verification")
    print("-" * 50)
    
    # 1. Initialize Vector Store
    try:
        embedding_function = EmbeddingModelFactory.get_embedding_model()
        vector_store = Chroma(
            persist_directory=str(settings.CHROMA_PERSIST_DIRECTORY),
            embedding_function=embedding_function,
            collection_name=settings.COLLECTION_NAME
        )
    except Exception as e:
        print(f"Error initializing vector store: {e}")
        return

    # 2. Define Test Queries
    queries = [
        "Motives ERP 的总部在哪里？",
        "远程办公的申请流程是什么？",
        "HR模块计划在什么时候开发？"
    ]

    # 3. Run Queries
    for query in queries:
        print(f"\nQuery: {query}")
        results = vector_store.similarity_search_with_score(query, k=1)
        
        if not results:
            print("No results found.")
            continue
            
        doc, score = results[0]
        print(f"Top Result (Score: {score:.4f}):")
        print(f"Source: {doc.metadata.get('filename')}")
        print(f"Content Snippet: {doc.page_content[:150]}...") 
        print("-" * 30)

if __name__ == "__main__":
    verify()
