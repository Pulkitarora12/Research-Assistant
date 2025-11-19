document.addEventListener('DOMContentLoaded', () => {
    chrome.storage.local.get(['researchNotes'], function (result) {
        if (result.researchNotes) {
            document.getElementById('notes').value = result.researchNotes;
        }
    });

    // ✅ Changed 'summarizeBtn' to 'summariseBtn'
    document.getElementById('summarizeBtn').addEventListener('click', summariseText);
    document.getElementById('saveNotesBtn').addEventListener('click', saveNotes);
    document.getElementById('downloadNotesBtn').addEventListener('click', downloadNotes);
    document.getElementById('translateBtn').addEventListener('click', translateText);
    document.getElementById('explainBtn').addEventListener('click', explainText);
    document.getElementById('explainInHindiBtn').addEventListener('click', explainInHindiText);
    document.getElementById('suggestBtn').addEventListener('click', suggestText);
});

async function summariseText() {
    try {
        showLoading();  // <- show while request is being made

        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        if (!result) {
            hideLoading();
            showResult('Please select some text first');
            return;
        }

        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: result, operation: 'summarise' })
        });

        if (!response.ok) {
            throw new Error(`API Error: ${response.status}`);
        }

        const text = await response.text();
        hideLoading();
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        hideLoading();
        console.error(error);
        showResult('Error: ' + error.message);
    }
}

function showLoading() {
    document.getElementById('results').innerHTML = `
        <div class="loading-message">Processing your request</div>
    `;
}

function hideLoading() {
    const loadingEl = document.querySelector('.loading-message');
    if (loadingEl) loadingEl.remove();
}


async function saveNotes() {
    const notes = document.getElementById('notes').value;
    chrome.storage.local.set({ 'researchNotes': notes }, function () {
        alert('Notes saved successfully');
    });
}


function showResult(content) {
    document.getElementById('results').innerHTML = `<div class="result-item"><div class="result-content">${content}</div></div>`;
}


async function explainText() {
    try {
        showLoading();

        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        if (!result) {
            hideLoading();
            showResult('Please select some text first');
            return;
        }

        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: result, operation: 'explain' })
        });

        if (!response.ok) throw new Error(`API Error: ${response.status}`);
        const text = await response.text();

        hideLoading();
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        hideLoading();
        showResult('Error : ' + error.message);
    }
}

async function explainInHindiText() {
    try {
        showLoading();

        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        if (!result) {
            hideLoading();
            showResult('Please select some text first');
            return;
        }

        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: result, operation: 'explainInHindi' })
        });

        if (!response.ok) throw new Error(`API Error: ${response.status}`);
        const text = await response.text();

        hideLoading();
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        hideLoading();
        showResult('Error : ' + error.message);
    }
}

async function suggestText() {
    try {
        showLoading();

        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        if (!result) {
            hideLoading();
            showResult('Please select some text first');
            return;
        }

        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: result, operation: 'suggest' })
        });

        if (!response.ok) throw new Error(`API Error: ${response.status}`);
        const text = await response.text();

        hideLoading();
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        hideLoading();
        showResult('Error : ' + error.message);
    }
}

async function translateText() {
    try {
        showLoading();

        const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        if (!result) {
            hideLoading();
            showResult('Please select some text first');
            return;
        }

        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ content: result, operation: 'translate' })
        });

        if (!response.ok) throw new Error(`API Error: ${response.status}`);
        const text = await response.text();

        hideLoading();
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        hideLoading();
        showResult('Error : ' + error.message);
    }
}

function downloadNotes() {
    chrome.storage.local.get(['researchNotes'], function (result) {
        const notes = result.researchNotes || '';

        if (!notes.trim()) {
            alert('No notes to download!');
            return;
        }

        // Create a Blob file
        const blob = new Blob([notes], { type: 'text/plain' });
        const url = URL.createObjectURL(blob);

        // Create temporary <a> tag to download the file
        const a = document.createElement('a');
        a.href = url;
        a.download = 'research_notes.txt'; // filename
        a.click();

        // Cleanup
        URL.revokeObjectURL(url);
    });
}

