const params = new URLSearchParams(window.location.search);
const tradeType = params.get("type");

loadData()
    .then(data => {

        const trades = data.allTrades.tradeList;
        const records = data.allRecords.recordList;

        const container = document.getElementById("trade-history-list");
        const heading = document.getElementById("history-title");

        while (container.firstChild) {
            container.removeChild(container.firstChild);
        }

        if (tradeType !== "borrowed" && tradeType !== "lent") {
            heading.textContent = "Trade history";

            const message = document.createElement("p");
            message.textContent = "Invalid trade category.";
            container.appendChild(message);

            return;
        }

        let filteredTrades = trades.filter(trade => {
            return trade.type.toLowerCase() === tradeType;
        });

        if (tradeType === "borrowed") {
            heading.textContent = "Borrowed Records History";
        } else {
            heading.textContent = "Lent Records History";
        }

        if (filteredTrades.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No trade history available.";
            container.appendChild(message);
            return;
        }

        filteredTrades.forEach(trade => {

            const record = trade.record;
            const person = trade.person;
            const dateInterval = trade.dateInterval;

            const index = records.findIndex(item => {
                return item.barcode === record.barcode 
                && item.title === record.title;
            });

            const card = document.createElement("div");
            card.classList.add("trade-card");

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

            const type = document.createElement("p");
            type.textContent = "Type: " + trade.type;
            card.appendChild(type);

            const personName = document.createElement("p");
            personName.textContent = "Person: " + person.name;
            card.appendChild(personName);

            const email = document.createElement("p");
            email.textContent = "Email: " + person.email;
            card.appendChild(email);

            const startDate = document.createElement("p");
            startDate.textContent = "Start date: " +
                formatDate(dateInterval.startDate, "Not available");
            card.appendChild(startDate);

            const dueDate = document.createElement("p");
            dueDate.textContent = "Due date: " +
                formatDate(dateInterval.dueDate, "Not available");
            card.appendChild(dueDate);

            const notes = document.createElement("p");

            if (trade.notes) {
                notes.textContent = "Notes: " + trade.notes;
            } else {
                notes.textContent = "Notes: No notes";
            }

            card.appendChild(notes);

            container.appendChild(card);
        });

    })
    .catch(error => {
        console.error("Could not load trade history:", error);

        const container = document.getElementById("trade-history-list");
        container.textContent = "Could not load trade history. Please try again.";
    });