loadData()
    .then(data => {

        const records = data.allRecords.recordList;
        const activeRecords = records.filter(record => !record.archived);

        const previewContainer = document.getElementById("record-preview");

        while (previewContainer.firstChild) {
            previewContainer.removeChild(previewContainer.firstChild);
        }

        if (activeRecords.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No records available yet.";
            previewContainer.appendChild(message);
        } else {
            activeRecords.slice(0, 4).forEach(record => {

                const index = records.indexOf(record);

                const card = createRecordCard(
                    record,
                    "vinyl.html?record=" + index
                );

                previewContainer.appendChild(card);
            });
        }

        let groupings = [];

        if (data.allGroupings) {
            groupings = data.allGroupings.groupings;
        }

        const activeGroupings = groupings.filter(grouping => !grouping.archived);

        const groupingPreview = document.getElementById("grouping-preview");

        while (groupingPreview.firstChild) {
            groupingPreview.removeChild(groupingPreview.firstChild);
        }

        if (activeGroupings.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No groupings available yet.";
            groupingPreview.appendChild(message);
        } else {
            activeGroupings.slice(0, 4).forEach(grouping => {

                const card = document.createElement("a");
                card.classList.add("grouping-card");
                const groupingIndex = groupings.indexOf(grouping);
                card.href = "grouping-details.html?grouping=" + groupingIndex;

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

                groupingPreview.appendChild(card);
            });
        }

        const statisticsContainer = document.getElementById("statistics-preview");

        while (statisticsContainer.firstChild) {
            statisticsContainer.removeChild(statisticsContainer.firstChild);
        }

        function getMostCommon(items) {

            const counts = {};

            for (let i = 0; i < items.length; i++) {
                const item = items[i];

                if (item) {
                    if (counts[item]) {
                        counts[item]++;
                    } else {
                        counts[item] = 1;
                    }
                }
            }

            let mostCommon = null;
            let highestCount = 0;

            for (let item in counts) {
                if (counts[item] > highestCount) {
                    mostCommon = item;
                    highestCount = counts[item];
                }
            }

            if (mostCommon === null) {
                return null;
            }

            return {
                name: mostCommon,
                count: highestCount
            };
        }

        const trades = data.allTrades.tradeList;
        const lentCounts = {};

        for (let i = 0; i < trades.length; i++) {
            const trade = trades[i];

            if (trade.type && trade.type.toLowerCase() === "lent") {
                if (trade.record && trade.record.title) {
                    const title = trade.record.title;

                    if (lentCounts[title]) {
                        lentCounts[title]++;
                    } else {
                        lentCounts[title] = 1;
                    }
                }
            }
        }

        let mostLent = null;
        let highestLentCount = 0;

        for (let title in lentCounts) {
            if (lentCounts[title] > highestLentCount) {
                mostLent = title;
                highestLentCount = lentCounts[title];
            }
        }

        let lentVisual = "No lending data";
        let lentDescription = "No records have been lent out yet.";

        if (mostLent !== null) {

            const record = activeRecords.find(record => record.title === mostLent);

            if (record) {
                let artist = "";

                if (record.artists) {
                    artist = record.artists.join(", ");
                }

                lentVisual = record.title + " - " + artist + " - " + record.year;
            } else {
                lentVisual = mostLent;
            }

            lentDescription = "Lent out " + highestLentCount + " times.";
        }

        const genres = [];

        for (let i = 0; i < activeRecords.length; i++) {
            const record = activeRecords[i];

            if (record.genres) {
                for (let j = 0; j < record.genres.length; j++) {
                    genres.push(record.genres[j]);
                }
            }
        }

        const mostCommonGenre = getMostCommon(genres);

        const decades = [];

        for (let i = 0; i < activeRecords.length; i++) {
            const year = activeRecords[i].year;

            if (year) {
                const decade = Math.floor(year / 10) * 10;
                decades.push(decade + "s");
            }
        }

        const mostCommonDecade = getMostCommon(decades);

        const artists = [];

        for (let i = 0; i < activeRecords.length; i++) {
            const record = activeRecords[i];

            if (record.artists) {
                for (let j = 0; j < record.artists.length; j++) {
                    artists.push(record.artists[j]);
                }
            }
        }

        const mostCommonArtist = getMostCommon(artists);

        function createStatisticCard(visual, title, description, styleClass) {

            const card = document.createElement("div");
            card.classList.add("statistic-card");

            const visualContainer = document.createElement("div");
            visualContainer.classList.add("statistic-visual", styleClass);
            visualContainer.textContent = visual;

            const heading = document.createElement("strong");
            heading.textContent = title;

            const text = document.createElement("p");
            text.textContent = description;

            card.appendChild(visualContainer);
            card.appendChild(heading);
            card.appendChild(text);

            statisticsContainer.appendChild(card);
        }

        createStatisticCard(
            lentVisual,
            "Most lent-out",
            lentDescription,
            "stat-lent"
        );

        let genreVisual = "No data";
        let genreDescription = "No genre data available.";

        if (mostCommonGenre) {
            genreVisual = mostCommonGenre.name;
            genreDescription = "You have " + mostCommonGenre.count +
                " records in this genre.";
        }

        createStatisticCard(
            genreVisual,
            "Most common genre",
            genreDescription,
            "stat-genre"
        );

        let decadeVisual = "No data";
        let decadeDescription = "No year data available.";

        if (mostCommonDecade) {
            decadeVisual = mostCommonDecade.name;
            decadeDescription = "You have " + mostCommonDecade.count +
                " titles from this decade.";
        }

        createStatisticCard(
            decadeVisual,
            "Most common decade",
            decadeDescription,
            "stat-decade"
        );

        let artistVisual = "No data";
        let artistDescription = "No artist data available.";

        if (mostCommonArtist) {
            artistVisual = mostCommonArtist.name;
            artistDescription = "You have " + mostCommonArtist.count +
                " records from this artist.";
        }

        createStatisticCard(
            artistVisual,
            "Most common artist",
            artistDescription,
            "stat-artist"
        );

    })
    .catch(error => {
        console.error("Could not load collection overview:", error);
    });