loadData()
    .then(data => {

        const trades = data.allTrades.tradeList;
        const records = data.allRecords.recordList;

        const borrowedContainer = document.getElementById("borrowed-records");
        const lentContainer = document.getElementById("lent-records");

        const borrowedTrades = trades.filter(trade => {
            return trade.type.toLowerCase() === "borrowed";
        });

        const lentTrades = trades.filter(trade => {
            return trade.type.toLowerCase() === "lent";
        });

        function displayTrades(tradeList, container) {

            while (container.firstChild) {
                container.removeChild(container.firstChild);
            }

            if (tradeList.length === 0) {
                const message = document.createElement("p");
                message.textContent = "No trades available.";
                container.appendChild(message);
                return;
            }

            tradeList.slice(0, 4).forEach(trade => {

                const record = trade.record;
                const person = trade.person;
                const dueDate = trade.dateInterval.dueDate;

                const index = records.findIndex(item => {
                    return item.barcode === record.barcode 
                    && item.title === record.title;
                });

                const card = document.createElement("div");
                card.classList.add("trade-card");

                const visual = document.createElement("div");
                visual.classList.add("trade-visual");

                const date = document.createElement("span");
                date.classList.add("trade-date");

                if (dueDate) {
                    date.textContent = formatDate(dueDate, "No due date");

                    const due = new Date(
                        dueDate.year,
                        dueDate.month - 1,
                        dueDate.day
                    );

                    const today = new Date();
                    today.setHours(0, 0, 0, 0);

                    if (due < today) {
                        date.classList.add("overdue");
                    }
                } else {
                    date.textContent = "No due date";
                }

                visual.appendChild(date);
                card.appendChild(visual);

                const title = document.createElement("h3");

                if (index !== -1) {
                    const link = document.createElement("a");
                    link.href = "vinyl.html?record=" + index;
                    link.textContent = record.title;
                    title.appendChild(link);
                } else {
                    title.textContent = record.title;
                }

                card.appendChild(title);

                const artists = document.createElement("p");
                artists.textContent = record.artists.join(", ");
                card.appendChild(artists);

                const personName = document.createElement("p");
                personName.textContent = "Person: " + person.name;
                card.appendChild(personName);

                container.appendChild(card);
            });
        }

        displayTrades(borrowedTrades, borrowedContainer);
        displayTrades(lentTrades, lentContainer);

    })
    .catch(error => {
        console.error("Could not load trades:", error);

        document.getElementById("borrowed-records").textContent =
            "Could not load trades. Please try again.";

        document.getElementById("lent-records").textContent =
            "Could not load trades. Please try again.";
    });