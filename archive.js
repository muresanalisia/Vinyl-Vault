loadData()
    .then(data => {

        const records = data.allRecords.recordList;
        const archivedRecords = records.filter(record => record.archived);

        const archiveContainer = document.getElementById("archive-preview");

        while (archiveContainer.firstChild) {
            archiveContainer.removeChild(archiveContainer.firstChild);
        }

        if (archivedRecords.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No archived records available yet.";
            archiveContainer.appendChild(message);
        } else {
            archivedRecords.slice(0, 4).forEach(record => {

                const index = records.indexOf(record);

                const card = createRecordCard(
                    record,
                    "vinyl.html?source=archive&record=" + index
                );

                archiveContainer.appendChild(card);
            });
        }

        let groupings = [];

        if (data.allGroupings) {
            groupings = data.allGroupings.groupings;
        }

        const archivedGroupings = groupings.filter(grouping => grouping.archived);

        const groupingContainer = document.getElementById("archived-grouping-preview");

        while (groupingContainer.firstChild) {
            groupingContainer.removeChild(groupingContainer.firstChild);
        }

        if (archivedGroupings.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No archived groupings available yet.";
            groupingContainer.appendChild(message);
        } else {
            archivedGroupings.slice(0, 4).forEach(grouping => {

                const card = document.createElement("a");
                const groupingIndex = groupings.indexOf(grouping);
                card.href = "grouping-details.html?grouping=" + groupingIndex;
                card.classList.add("grouping-card");

                const title = document.createElement("h3");
                title.textContent = grouping.name;

                const recordCount = document.createElement("p");

                let numberOfRecords = 0;

                if (grouping.records) {
                    numberOfRecords = grouping.records.length;
                }

                recordCount.textContent = numberOfRecords + " records";

                card.appendChild(title);
                card.appendChild(recordCount);

                groupingContainer.appendChild(card);
            });
        }

    })
    .catch(error => {
        console.error("Could not load archive:", error);
    });