loadData()
    .then(data => {

        const groupings = data.allGroupings.groupings;
        const container = document.getElementById("archived-grouping-list");
        const searchInput = document.getElementById("search-archived-groupings");

        const archivedGroupings = groupings.filter(grouping => {
            return grouping.archived;
        });

        function displayGroupings(searchText = "") {

            while (container.firstChild) {
                container.removeChild(container.firstChild);
            }

            const filteredGroupings = archivedGroupings.filter(grouping => {

                const groupingName = grouping.name.toLowerCase();

                let recordDetails = "";

                grouping.records.forEach(record => {
                    recordDetails += record.title + " ";
                    recordDetails += record.artists.join(" ") + " ";
                });

                recordDetails = recordDetails.toLowerCase();

                return groupingName.includes(searchText) ||
                    recordDetails.includes(searchText);
            });

            if (filteredGroupings.length === 0) {
                const message = document.createElement("p");
                message.textContent = "No archived groupings found.";
                container.appendChild(message);
                return;
            }

            filteredGroupings.forEach(grouping => {

                const groupingIndex = groupings.indexOf(grouping);

                const card = document.createElement("a");
                card.classList.add("grouping-card");
                card.href = "grouping-details.html?grouping=" + groupingIndex;

                const title = document.createElement("h3");
                title.textContent = grouping.name;
                card.appendChild(title);

                const recordCount = document.createElement("p");
                recordCount.textContent = grouping.records.length + " records";
                card.appendChild(recordCount);

                container.appendChild(card);
            });
        }

        displayGroupings();

        searchInput.addEventListener("input", () => {
            displayGroupings(searchInput.value.toLowerCase().trim());
        });

    })
    .catch(error => {
        console.error("Error loading archived groupings:", error);

        document.getElementById("archived-grouping-list").textContent =
            "Could not load archived groupings. Please try again.";
    });