loadData()
    .then(data => {

        const records = data.allRecords.recordList;
        const archivedRecords = records.filter(record => record.archived);

        const recordContainer = document.getElementById("archive-record-list");
        const searchInput = document.getElementById("search-archive");
        const sortSelect = document.getElementById("sort-archive");

        function displayRecords() {

            while (recordContainer.firstChild) {
                recordContainer.removeChild(recordContainer.firstChild);
            }

            const searchText = searchInput.value.toLowerCase().trim();

            let filteredRecords = archivedRecords.filter(record => {

                const title = record.title.toLowerCase();
                const artists = record.artists.join(", ").toLowerCase();

                return title.includes(searchText) || artists.includes(searchText);
            });

            if (sortSelect.value === "title") {
                filteredRecords.sort((a, b) => {
                    return a.title.localeCompare(b.title);
                });
            }

            if (sortSelect.value === "year-asc") {
                filteredRecords.sort((a, b) => {

                    if (!a.year) return 1;
                    if (!b.year) return -1;

                    return a.year - b.year;
                });
            }

            if (sortSelect.value === "year-desc") {
                filteredRecords.sort((a, b) => {

                    if (!a.year) return 1;
                    if (!b.year) return -1;

                    return b.year - a.year;
                });
            }

            if (filteredRecords.length === 0) {
                const message = document.createElement("p");
                message.textContent = "No archived records found.";
                recordContainer.appendChild(message);
                return;
            }

            filteredRecords.forEach(record => {

                const index = records.indexOf(record);

                const card = createRecordCard(
                    record,
                    "vinyl.html?source=archive&record=" + index
                );

                recordContainer.appendChild(card);
            });
        }

        displayRecords();

        searchInput.addEventListener("input", displayRecords);
        sortSelect.addEventListener("change", displayRecords);

    })
    .catch(error => {
        console.error("Could not load archive:", error);

        const recordContainer = document.getElementById("archive-record-list");
        recordContainer.textContent = "Could not load archive. Please try again.";
    });