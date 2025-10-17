# Java Batik Ontology Search Engine

This repository contains the Java codebase I wrote as a proof-of-concept for a friend's academic Tesis. I collaborated with them to understand their research on Indonesian Batik and built this **web-based application** to turn their conceptual model into a functional semantic search engine.

The system uses a combination of classic Natural Language Processing (NLP) techniques, a TF-IDF weighting model, and an Ontology-based knowledge graph to perform semantic searches on a corpus of documents about Batik.

## Core Concepts & Technology

* **Language:** Java
* **Web Framework:** Java Servlets
* **Semantic Web:** The application uses the **Apache Jena** framework to load and query a formal Batik Ontology (`.owl` file) using **SPARQL**.
* **NLP Pipeline:** It implements a foundational NLP pipeline for the Indonesian language using the **JSastrawi** library, including:
    * Tokenization
    * Stop-word Removal
    * Stemming (Lemmatization)
* **Information Retrieval:** It calculates **Term Frequency-Inverse Document Frequency (TF-IDF)** to determine term importance and ranks documents based on their relevance to a user's query.
* **Evaluation:** The system scientifically evaluates the quality of its search results by calculating **Precision & Recall** metrics.

## How It Works

The application operates as a web service (`SearchServlet.java`) that performs a two-phase process for each user query:

1.  **Document Indexing & Analysis:**
    * It reads a local collection of text documents about Batik.
    * For each document, it performs the full NLP pipeline (tokenize, remove stop-words, stem).
    * It then calculates the TF-IDF weight for every significant term in the documents, creating a weighted vector for each document.

2.  **Query, Ranking, & Evaluation:**
    * It takes a user's search query from the web interface.
    * The query is processed through the same NLP pipeline.
    * The system calculates a similarity score (cosine similarity) between the query vector and each document vector to determine relevance.
    * Documents are ranked based on this score.
    * Finally, it uses a pre-defined set of tags to calculate the precision and recall of the search results, providing a quantitative measure of the engine's accuracy.
