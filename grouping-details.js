const params = new URLSearchParams(window.location.search);
const groupingIndex = Number(params.get("grouping"));

loadData()
    .then(data => {

        const groupings = data.allGroupings.groupings;
        const records = data.allRecords.recordList;

        const grouping = groupings[groupingIndex];

        const title = document.getElementById("grouping-title");
        const count = document.getElementById("grouping-count");
        const container = document.getElementById("grouping-records");

        if (!grouping) {
            title.textContent = "Grouping not found.";
            return;
        }

        const groupingRecords = [];

        grouping.records.forEach(record => {

            const index = records.findIndex(item => {
                return item.barcode === record.barcode 
                && item.title === record.title;
            });

            if (index !== -1 && (grouping.archived || !records[index].archived)) {
                groupingRecords.push({
                    record: records[index],
                    index: index
                });
            }
        });

        title.textContent = grouping.name;
        count.textContent = groupingRecords.length + " records";

        if (groupingRecords.length === 0) {
            container.textContent = "No records in this grouping.";
            return;
        }

        groupingRecords.forEach(item => {
            const card = createRecordCard(
                item.record,
                "vinyl.html?record=" + item.index + "&grouping=" + groupingIndex
            );

            container.appendChild(card);
        });

    })
    .catch(error => {
        console.error("Could not load grouping:", error);

        document.getElementById("grouping-title").textContent =
            "Could not load grouping. Please try again.";
    });