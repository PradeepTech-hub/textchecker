// ================= DATABASE =================
const database = {
    "java programming": {
        dataset: "java.txt",
        url: "https://www.java.com"
    },
    "python programming": {
        dataset: "python.txt",
        url: "https://www.python.org"
    },
    "html css": {
        dataset: "web.txt",
        url: "https://developer.mozilla.org/en-US/"
    },
    "data structures": {
        dataset: "datastructures.txt",
        url: "https://www.geeksforgeeks.org/data-structures/"
    }
};

// ================= FILE UPLOAD =================
document.addEventListener("DOMContentLoaded", () => {

    const fileUpload = document.getElementById("fileUpload");
    if (fileUpload) {
        fileUpload.addEventListener("change", function () {
            const file = this.files[0];
            if (!file) return;

            const reader = new FileReader();
            reader.onload = function (e) {
                document.getElementById("inputText").value = e.target.result;
            };
            reader.readAsText(file);
        });
    }

    loadHistory(); // runs only on results.html
});

// ================= CHECK PLAGIARISM =================
function checkPlagiarism() {

    const inputBox = document.getElementById("inputText");
    const tableBody = document.querySelector("#resultsTable tbody");

    if (!inputBox || !tableBody) return;

    const inputText = inputBox.value.toLowerCase().trim();
    tableBody.innerHTML = "";

    if (inputText === "") {
        alert("Please enter some text!");
        return;
    }

    const inputWords = inputText.split(/\s+/);
    let found = false;

    let history =
        JSON.parse(localStorage.getItem("plagiarismHistory")) || [];

    Object.keys(database).forEach(key => {

        if (inputText.includes(key)) {
            found = true;

            let matchCount = 0;
            const keyWords = key.split(" ");

            keyWords.forEach(word => {
                if (inputWords.includes(word)) {
                    matchCount++;
                }
            });

            const percent =
                ((matchCount / inputWords.length) * 100).toFixed(2);

            const level =
                percent < 30 ? "low" :
                percent < 60 ? "medium" : "high";

            // ---------- SHOW RESULT ON SAME PAGE ----------
            const row = `
                <tr>
                    <td>${key}</td>
                    <td>${database[key].dataset}</td>
                    <td>
                        <a href="${database[key].url}" target="_blank">
                            Visit Source
                        </a>
                    </td>
                    <td class="${level}">
                        ${percent}%
                    </td>
                </tr>
            `;
            tableBody.innerHTML += row;

            // ---------- SAVE TO HISTORY ----------
            history.push({
                text: key,
                dataset: database[key].dataset,
                url: database[key].url,
                percent: percent,
                level: level
            });
        }
    });

    if (!found) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="4">No plagiarism detected</td>
            </tr>
        `;
    }

    localStorage.setItem("plagiarismHistory", JSON.stringify(history));
}

// ================= LOAD HISTORY (results.html) =================
function loadHistory() {

    const tableBody = document.querySelector("#resultsTable tbody");
    if (!tableBody) return;

    const history =
        JSON.parse(localStorage.getItem("plagiarismHistory")) || [];

    tableBody.innerHTML = "";

    if (history.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="4">No plagiarism checks done yet</td>
            </tr>
        `;
        return;
    }

    history.forEach(item => {
        const row = `
            <tr>
                <td>${item.text}</td>
                <td>${item.dataset}</td>
                <td>
                    <a href="${item.url}" target="_blank">
                        Visit Source
                    </a>
                </td>
                <td class="${item.level}">
                    ${item.percent}%
                </td>
            </tr>
        `;
        tableBody.innerHTML += row;
    });
}

// ================= CLEAR HISTORY =================
function clearHistory() {
    if (confirm("Are you sure you want to clear plagiarism history?")) {
        localStorage.removeItem("plagiarismHistory");
        loadHistory();
    }
}
