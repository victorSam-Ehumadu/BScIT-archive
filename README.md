# 🎓 Richfield BScIT Degree Archive (2024–2026)

A complete archive of my coursework, lab exercises, coding assignments, and study implementations from Year 1 through Year 3 of the **Bachelor of Science in Information Technology (BScIT)** at Richfield (Umhlanga Campus).

I created this repository so incoming and lower-year BScIT students have a clear reference point for practical implementations across Java, Python, Android, Web Development, Databases, and AI/Robotics.

> **⚠️ Academic Integrity Notice:**  
> This repository is shared strictly as a **study and learning reference**. Do not copy-paste code directly into your own assignments or practicals—use it to understand patterns, debug your own logic, and see how concepts fit together.

---

## 🛠️ Core Tech Stack Covered

* **Languages:** Java, Python, JavaScript, HTML5/CSS3, SQL, C++
* **Mobile & Desktop:** Android SDK (Java, XML Layouts, RecyclerView, SQLite), Java Swing, JDBC, Java Servlets
* **Data Science, ML & AI:** `pandas`, `numpy`, `scikit-learn`, XGBoost, OpenCV, PyTorch, Hugging Face Transformers, LangChain, FAISS
* **Tools & Environments:** Android Studio, NetBeans, VS Code, MySQL Workbench, Cisco Packet Tracer

---

## 📂 Repository Structure

### 📘 Year 1

#### Semester 1
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Information-Systems-511`](./Year%201/Semester-1/Information-Systems-511) | Systems analysis fundamentals, SDLC, business process modeling |
| [`Mathematics-511`](./Year%201/Semester-1/Mathematics-511) | Discrete mathematics, logic, sets, and foundational calculations |
| [`Networks-511`](./Year%201/Semester-1/Networks-511) | OSI/TCP-IP models, IP addressing, subnetting, basic topologies |
| [`Programming-511`](./Year%201/Semester-1/Programming-511) | Intro to programming logic, control structures, arrays, functions |
| [`Web-Tech 511`](./Year%201/Semester-1/Web-Tech%20511) | Semantic HTML5, CSS3 styling, responsive page layouts |

#### Semester 2
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Data-Science-500`](./Year%201/Semester-2/Data-Science-500) | Intro to data workflows, exploratory analysis, basic Python data handling |
| [`Information-Systems-512`](./Year%201/Semester-2/Information-Systems-512) | Requirements gathering, UML diagrams, system design specifications |
| [`Mathematic-512`](./Year%201/Semester-2/Mathematic-512) | Linear algebra, matrices, probability foundations for computing |
| [`Networks-512`](./Year%201/Semester-2/Networks-512) | Routing, switching, VLANs, Cisco Packet Tracer simulations |
| [`Programming-512`](./Year%201/Semester-2/Programming-512) | Object-Oriented Programming (OOP) principles, classes, inheritance |
| [`Web-Technology-512`](./Year%201/Semester-2/Web-Technology-512) | JavaScript DOM manipulation, form validation, interactive web pages |

---

### 📗 Year 2

#### Semester 1
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Cloud-Computing-600`](./Year%202/Semester-1/Cloud-Computing-600) | Cloud service models (IaaS/PaaS/SaaS), deployment architectures, virtualization |
| [`Data-Manipulation-and-Visualisation-600`](./Year%202/Semester-1/Data-Manipulation-and-Visualisation-600) | Data cleaning, transformation (`pandas`), visual storytelling & charts |
| [`Database-Systems-600`](./Year%202/Semester-1/Database-Systems-600) | Relational schema design, ERDs, normalization, SQL queries & joins |
| [`Information-Systems-621`](./Year%202/Semester-1/Information-Systems-621) | Enterprise systems, IT governance, project feasibility |
| [`Programming-621`](./Year%202/Semester-1/Programming-621) | Intermediate OOP, exception handling, file I/O, collections |

#### Semester 2
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Big-Data-and-IOT-600`](./Year%202/Semester-2/Big-Data-and-IOT-600) | IoT sensor architectures, distributed data pipelines, big data ecosystems |
| [`Information-Systems-622`](./Year%202/Semester-2/Information-Systems-622) | IT service management, enterprise architecture, system integration |
| [`Machine-Learning-600`](./Year%202/Semester-2/Machine-Learning-600) | Supervised/unsupervised learning, feature engineering, model evaluation |
| [`Programming-622`](./Year%202/Semester-2/Programming-622) | GUI development, event-driven programming, multithreading basics |
| [`Statistics-for-Data-Science-600`](./Year%202/Semester-2/Statistics-for-Data-Science-600) | Hypothesis testing, distributions, regression, statistical inference |

---

### 📕 Year 3

#### Semester 1
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Artificial-Intelligence-700`](./Year%203/Semester-1/Artificial-Intelligence-700) | Search algorithms (A*), knowledge representation, NLP & RAG pipelines |
| [`Cyber-Security-700`](./Year%203/Semester-1/Cyber-Security-700) | Cryptography, network security, vulnerability assessment, POPIA/ethics |
| [`Human-Computer-Interaction-700`](./Year%203/Semester-1/Human-Computer-Interaction-700) | Usability heuristics, wireframing, user-centered UI/UX design |
| [`Machine-Learning-700`](./Year%203/Semester-1/Machine-Learning-700) | Ensemble models (Random Forest, XGBoost), transformers, fine-tuning |
| [`Programming-731`](./Year%203/Semester-1/Programming-731) | Advanced Java architecture, design patterns, data structures |
| [`Software-Engineering-700`](./Year%203/Semester-1/Software-Engineering-700) | Agile workflows, software testing (BVA), version control, CI/CD concepts |

#### Semester 2
| Module Folder | Focus & Key Topics |
| :--- | :--- |
| [`Autonomous-Systems-and-Robotics-700`](./Year%203/Semester-2/Autonomous-Systems-and-Robotics-700) | Sensor fusion (Kalman filters), PID controllers, OpenCV, Q-learning, Raft consensus |
| [`Mobile-App-Development-700`](./Year%203/Semester-2/Mobile-App-Development-700) | Native Android (Java), `RecyclerView`, `SQLiteOpenHelper`, XML layout optimization |
| [`Operating-Systems-700`](./Year%203/Semester-2/Operating-Systems-700) | Process scheduling, memory management, concurrency, deadlocks |
| [`Programming-732`](./Year%203/Semester-2/Programming-732) | Desktop & web enterprise apps: Java Swing, JDBC (`PreparedStatement`), Servlets |

---

## 🚀 How to Run Projects Locally

Because large dependency folders (`node_modules`, `build`, `.gradle`, `.venv`) and datasets are excluded via `.gitignore`:

1. **Java / NetBeans / Swing Projects:** Open the module subfolder in NetBeans or IntelliJ, ensure your JDK is configured, and attach any required connectors (e.g., `MySQL Connector/J` for JDBC labs).
2. **Android Projects (`Mobile-App-Development-700`):** Open the project folder in **Android Studio** and let Gradle automatically download the required SDK dependencies.
3. **Python / ML / Robotics Scripts:** Create a virtual environment and install dependencies:
   ```bash
   python -m venv .venv
   .venv\Scripts\activate
   pip install -r requirements.txt

## 🚀 How to Run Projects Locally

Heavy build directories (`node_modules`, `build`, `target`, `.gradle`, `__pycache__`) and large datasets are excluded via `.gitignore` to keep this repository lightweight. To run a project locally:

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/YOUR_USERNAME/richfield-bscit-archive.git](https://github.com/YOUR_USERNAME/richfield-bscit-archive.git)
   cd richfield-bscit-archive