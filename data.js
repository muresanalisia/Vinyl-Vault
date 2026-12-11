function loadData() {
    return fetch("../utils/vinylvault.json")
        .then(response => {
            if (!response.ok) {
                throw new Error("Could not load vinylvault.json");
            }

            return response.json();
        });
}

function createRecordCard(record, linkAddress) {
    const card = document.createElement("div");
    card.classList.add("record-card");

    const title = document.createElement("h3");
    title.textContent = record.title;

    const artist = document.createElement("p");

    if (record.artists) {
        artist.textContent = record.artists.join(", ");
    }

    card.appendChild(title);
    card.appendChild(artist);

    const link = document.createElement("a");
    link.href = linkAddress;
    link.appendChild(card);

    return link;
}

function formatDate(date, missingText) {
    if (!date) {
        return missingText;
    }

    return date.day + "/" + date.month + "/" + date.year;
}