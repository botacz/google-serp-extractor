
const form = document.getElementById("search-form");
const input = document.getElementById("query");
const statusText = document.getElementById("status");
const searchButton = document.getElementById("search-button");

const resultsContainer = document.getElementById("results");
const exportButtons = document.getElementById("export-buttons");

const jsonButton = document.getElementById("download-json");
const csvButton = document.getElementById("download-csv");

let searchResults = [];

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const query = input.value.trim();

    searchButton.disabled = true;
    statusText.textContent = "Vyhledávám...";

    searchResults = [];
    resultsContainer.replaceChildren();
    exportButtons.hidden = true;

    try {
        const response = await fetch(
            `/api/search?q=${encodeURIComponent(query)}`
        );

        if (!response.ok) {
            if (response.status === 429) {
                throw new Error(
                    "Příliš mnoho požadavků. Zkuste to později."
                );
            }

            throw new Error(`HTTP ${response.status}`);
        }

        searchResults = await response.json();

        renderResults(searchResults);

        statusText.textContent =
            `Nalezeno ${searchResults.length} výsledků.`;

        exportButtons.hidden = false;

    } catch (error) {
        statusText.textContent = `Chyba: ${error.message}`;

    } finally {
        searchButton.disabled = false;
    }
});

function renderResults(results) {
    resultsContainer.replaceChildren();

    for (const result of results) {
        const card = document.createElement("article");
        card.className = "result";

        const title = document.createElement("h3");
        title.textContent =
            `${result.position}. ${result.title}`;

        const link = document.createElement("a");
        link.textContent = result.url;

        try {
            const url = new URL(result.url);

            if (url.protocol === "https:" ||
                url.protocol === "http:") {
                link.href = url.href;
                link.target = "_blank";
                link.rel = "noopener noreferrer";
            }
        } catch {
            // Invalid URL
        }

        const snippet = document.createElement("p");
        snippet.textContent = result.snippet;

        card.append(title, link, snippet);
        resultsContainer.appendChild(card);
    }
}

function downloadFile(content, filename, mimeType) {
    const blob = new Blob([content], {
        type: mimeType
    });

    const url = URL.createObjectURL(blob);

    const link = document.createElement("a");
    link.href = url;
    link.download = filename;

    document.body.appendChild(link);
    link.click();
    link.remove();

    setTimeout(() => URL.revokeObjectURL(url), 1000);
}

jsonButton.addEventListener("click", () => {
    const json = JSON.stringify(searchResults, null, 2);

    downloadFile(
        json,
        "google-results.json",
        "application/json"
    );
});

function escapeCsv(value) {
    let text = String(value ?? "");

    if (/^\s*[=+\-@]/.test(text) ||
        /^[\t\r\n]/.test(text)) {
        text = "'" + text;
    }

    return `"${text.replaceAll('"', '""')}"`;
}

csvButton.addEventListener("click", () => {
    const header = "position,title,url,snippet";

    const rows = searchResults.map(result =>
        [
            result.position,
            result.title,
            result.url,
            result.snippet
        ].map(escapeCsv).join(",")
    );

    const csv = [header, ...rows].join("\r\n");

    downloadFile(
        "\uFEFF" + csv,
        "google-results.csv",
        "text/csv;charset=utf-8"
    );
});
