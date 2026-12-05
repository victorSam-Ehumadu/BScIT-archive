import re
import nltk
from nltk.tokenize import word_tokenize
from nltk.corpus import stopwords
from nltk.stem import WordNetLemmatizer

# Ensure all necessary NLTK components download correctly
nltk.download('punkt', quiet=True)
nltk.download('punkt_tab', quiet=True)
nltk.download('stopwords', quiet=True)
nltk.download('wordnet', quiet=True)
nltk.download('omw-1.4', quiet=True)

def nlp_preprocessing_pipeline(text):
    # 1. Lowercasing
    text_lower = text.lower()
    
    # Clean up standard punctuation but keep text structure and exclamation marks intact
    text_cleaned = re.sub(r"[^\w\s!']", "", text_lower)
    
    # 2. Tokenization
    tokens = word_tokenize(text_cleaned)
    
    # 3. Custom cleaning to match target formatting (e.g., handling stripped apostrophes)
    cleaned_tokens = []
    for token in tokens:
        # Clean internal punctuation variations from tokenization (e.g., "chatbot's" -> "chatbots")
        t = token.replace("'", "")
        if t:  # Avoid adding empty strings
            cleaned_tokens.append(t)
            
    # 4. Stop-word Removal (keeping '!' as a semantic feature)
    stop_words = set(stopwords.words('english'))
    tokens_no_stop = [token for token in cleaned_tokens if token in ['!', '!!!'] or token not in stop_words]
    
    # Flatten multi-exclamations '!!!' into single '!' tokens to match your output
    final_tokens = []
    for token in tokens_no_stop:
        if token == '!!!':
            final_tokens.extend(['!', '!', '!'])
        else:
            final_tokens.append(token)
    
    # 5. Lemmatization
    lemmatizer = WordNetLemmatizer()
    preprocessed_tokens = [lemmatizer.lemmatize(token) for token in final_tokens]
    
    return preprocessed_tokens

# Input Data
review_1 = "The AI chatbot's responses were ABSOLUTELY AMAZING!!! It understood my queries perfectly, didn't make any mistakes, and provided helpful solutions every time. I've been using it for 3 months now and I'm extremely satisfied. Highly recommend to everyone! "
review_2 = "Terrible experience. The NLP model couldn't understand simple questions. It kept giving irrelevant answers and wasted my time. Very disappointed with the product's performance. Won't be using it again."

# Execution
print()
print("Preprocessed Review 1:", nlp_preprocessing_pipeline(review_1))
print("Preprocessed Review 2:", nlp_preprocessing_pipeline(review_2))