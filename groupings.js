loadData()
    .then(data => {

        const groupings = data.allGroupings.groupings;
        const records = data.allRecords.recordList;
        const container = document.getElementById("grouping-list");
        const searchInput = document.getElementById("search-groupings");

        const activeGroupings = groupings.filter(grouping => {
            return !grouping.archived;
        });

        function displayGroupings(searchText = "") {

            while (container.firstChild) {
                container.removeChild(container.firstChild);
            }

            const filteredGroupings = activeGroupings.filter(grouping => {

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
                message.textContent = "No groupings found.";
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

                let numberOfRecords = 0;

                grouping.records.forEach(record => {
                    const index = records.findIndex(item => {
                        return item.barcode === record.barcode &&
                            item.title === record.title;
                    });

                    if (index !== -1 && !records[index].archived) {
                        numberOfRecords++;
                    }
                });

                recordCount.textContent = numberOfRecords + " records";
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
        console.error("Could not load groupings:", error);

        document.getElementById("grouping-list").textContent =
            "Could not load groupings. Please try again.";
    });