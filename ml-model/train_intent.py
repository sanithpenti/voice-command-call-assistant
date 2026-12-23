from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import StratifiedKFold, cross_val_predict
from sklearn.metrics import classification_report
from sklearn.pipeline import make_pipeline

# 1. Data: example sentences for each intent (add your own)
data = {
    "answer": ["answer", "answer the call", "pick up", "pick up the call", "accept",
               "accept the call", "please answer", "take the call", "yes answer it",
               "attend the call", "lift the call", "pick it up"],
    "reject": ["reject", "reject the call", "decline", "decline the call", "cut the call",
               "hang up", "please reject", "disconnect the call", "cut it",
               "decline it", "end the call", "reject it"],
    "none":   ["don't answer", "do not answer", "don't pick up", "do not accept",
               "don't cut the call", "don't reject", "who is calling", "wait a minute",
               "call mom", "what time is it", "not now", "hello there"],
}
texts = [t for items in data.values() for t in items]
labels = [name for name, items in data.items() for _ in items]

# 2. TF-IDF turns text into numbers; logistic regression learns a weight per word
model = make_pipeline(
    TfidfVectorizer(ngram_range=(1, 2)),   # single words and word pairs
    LogisticRegression(C=10, max_iter=1000),
)

# 3. Test on sentences the model has not seen (4-fold cross-validation)
cv = StratifiedKFold(n_splits=4, shuffle=True, random_state=42)
predicted = cross_val_predict(model, texts, labels, cv=cv)
print(classification_report(labels, predicted))

# 4. Train on everything and try some phrases
model.fit(texts, labels)
for phrase in ["answer the call", "don't answer the call", "cut the call", "never pick up"]:
    probs = model.predict_proba([phrase])[0]
    print(f"{phrase!r} -> {model.classes_[probs.argmax()]} ({probs.max():.2f})")
