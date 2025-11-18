chrome.runtime.onInstalled.addListener(() => {
    console.log("Background worker active");
});

chrome.sidePanel.setPanelBehavior({
    openPanelOnActionClick: true
});
