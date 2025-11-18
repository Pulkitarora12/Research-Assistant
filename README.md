# 📚 Research Assistant - AI-Powered Chrome Extension

An intelligent Chrome extension that helps you research and understand online content using Google's Gemini AI. Select any text on a webpage and instantly get summaries, explanations, translations, and more!

---

## ✨ Features

- **📝 Summarize** - Get concise summaries of selected text in simple language
- **💡 Explain** - Understand complex topics with easy-to-understand explanations
- **Explain in Hindi** - Get explanations in simple Hindi language
- **🌐 Translate** - Translate English text to Hindi instantly
- **🔍 Suggest** - Get related topics and further reading suggestions
- **📓 Research Notes** - Take and save notes locally while browsing

---

<img width="953" height="758" alt="image" src="https://github.com/user-attachments/assets/08cd609f-118b-4488-b47e-c1006559be4d" />

---

<img width="1532" height="883" alt="image" src="https://github.com/user-attachments/assets/95584cc2-0037-42fe-a85f-3954ef01de1b" />




## 🎯 Use Cases

- **Students** - Understand difficult concepts while studying online
- **Researchers** - Quickly summarize academic papers and articles
- **Language Learners** - Translate and understand content in Hindi
- **Content Creators** - Get topic suggestions and research ideas
- **General Browsing** - Make sense of complex web content

---

## 🏗️ Tech Stack

### Frontend (Chrome Extension)
- **Manifest V3** - Latest Chrome extension architecture
- **Vanilla JavaScript** - No dependencies, lightweight
- **Chrome Storage API** - Local note persistence
- **Side Panel API** - Modern UI integration

### Backend (Spring Boot)
- **Java 17+**
- **Spring Boot 3.x**
- **Spring WebFlux** - Reactive web client for API calls
- **Jackson** - JSON parsing
- **Google Gemini AI API** - Natural language processing

---

## 📋 Prerequisites

- **Chrome Browser** (version 114+)
- **Java 17 or higher**
- **Maven 3.6+**
- **Google Gemini API Key** ([Get one here](https://makersuite.google.com/app/apikey))

---

## 🚀 Installation & Setup

### Backend Setup

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/research-assistant.git
cd research-assistant/backend
```

2. **Configure API Key**

Create `application.properties` in `src/main/resources/`:

```properties
# Server Configuration
server.port=8080

# Gemini AI Configuration
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
gemini.api.key=YOUR_GEMINI_API_KEY_HERE
```

3. **Build and Run**
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start at `http://localhost:8080`

### Extension Setup

1. **Navigate to extension directory**
```bash
cd ../extension
```

2. **Load in Chrome**
   - Open Chrome and go to `chrome://extensions/`
   - Enable **Developer mode** (top right toggle)
   - Click **Load unpacked**
   - Select the `extension` folder

3. **Test the extension**
   - Visit any webpage
   - Select some text
   - Click the extension icon
   - Choose an action (Summarize, Explain, etc.)

---

## 📁 Project Structure

```
research-assistant/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/research/assistant/
│   │   │   │   ├── controller/
│   │   │   │   │   └── ResearchController.java
│   │   │   │   ├── service/
│   │   │   │   │   └── ResearchService.java
│   │   │   │   ├── entity/
│   │   │   │   │   ├── ResearchRequest.java
│   │   │   │   │   └── GeminiResponse.java
│   │   │   │   └── ResearchAssistantApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
└── extension/
    ├── manifest.json
    ├── sidePanel.html
    ├── sidePanel.css
    ├── sidePanel.js
    ├── background.js
    └── icons/
        ├── icon16.png
        ├── icon48.png
        └── icon128.png
```

---

## 🔌 API Reference

### Process Content

**Endpoint:** `POST /api/research/process`

**Request Body:**
```json
{
  "content": "Your selected text here",
  "operation": "summarise"
}
```

**Operations:**
- `summarise` - Generate a concise summary
- `explain` - Provide simple explanation
- `explainInHindi` - Explain in Hindi language
- `translate` - Translate to Hindi
- `suggest` - Suggest related topics

**Response:**
```
Plain text response from Gemini AI
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/research/process \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Quantum computing uses quantum mechanics principles...",
    "operation": "summarise"
  }'
```

---

## 🎨 Extension Features Breakdown

### 1. Text Selection Processing
```javascript
// Captures selected text from any webpage
const [{ result }] = await chrome.scripting.executeScript({
    target: { tabId: tab.id },
    function: () => window.getSelection().toString()
});
```

### 2. AI Operations
The extension supports 5 AI-powered operations:

| Operation | Description | Use Case |
|-----------|-------------|----------|
| **Summarise** | Creates concise summaries | Long articles, papers |
| **Explain** | Simplifies complex text | Technical content |
| **Explain in Hindi** | Hindi explanations | Language learners |
| **Translate** | English to Hindi | Quick translations |
| **Suggest** | Related topics | Research expansion |

### 3. Local Notes Storage
```javascript
// Notes persist across sessions using Chrome Storage API
chrome.storage.local.set({ 'researchNotes': notes });
```

---

## 🔒 Security & Privacy

- ✅ **Local Storage** - Notes stored only in your browser
- ✅ **On-Demand Processing** - Text sent to API only when you click an action
- ✅ **No Data Retention** - Backend doesn't store any user data
- ✅ **Secure Communication** - HTTPS for API calls (in production)
- ⚠️ **API Usage** - Selected text is processed by Google Gemini AI

---

## 📈 Future Enhancements

- [ ] Support for more languages (Spanish, French, German)
- [ ] PDF text extraction and processing
- [ ] Export notes to Markdown/PDF
- [ ] Custom AI prompts
- [ ] History of processed contents
---
