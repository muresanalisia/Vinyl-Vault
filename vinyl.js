const params = new URLSearchParams(window.location.search);

const recordIndex = Number(params.get("record"));
const source = params.get("source");

const backButton = document.getElementById("back-button");

if (source === "wishlist") {
    backButton.href = "wishlist.html";
} else if (source === "archive") {
    backButton.href = "my-archive.html";
} else {
    backButton.href = "my-collection.html";
}

loadData()
    .then(data => {

        let records = [];

        if (source === "wishlist") {
            records = data.allWishlist.records;
        } else {
            records = data.allRecords.recordList;
        }

        const record = records[recordIndex];

        const vinylName = document.getElementById("vinyl-name");
        const vinylInfo = document.getElementById("vinyl-info");

        if (!params.has("record") || !Number.isInteger(recordIndex) || !record) {
            vinylName.textContent = "Vinyl not found";

            const message = document.createElement("p");
            message.textContent = "The selected record could not be found.";
            vinylInfo.appendChild(message);

            return;
        }

        vinylName.textContent = record.title;

        if (record.artists) {
            document.getElementById("vinyl-artist").textContent =
                record.artists.join(", ");
        }

        document.getElementById("vinyl-year").textContent =
            record.year || "Not available";

        document.getElementById("vinyl-version").textContent =
            record.version || "Not available";

        if (record.genres) {
            document.getElementById("vinyl-genre").textContent =
                record.genres.join(", ");
        }

        document.getElementById("vinyl-barcode").textContent =
            record.barcode || "Not available";

    })
    .catch(error => {

        console.error("Could not load vinyl:", error);

        document.getElementById("vinyl-name").textContent =
            "Could not load vinyl";

        document.getElementById("vinyl-info").textContent =
            "Could not load the vinyl information. Please try again.";
    });