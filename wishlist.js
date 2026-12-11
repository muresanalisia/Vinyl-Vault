loadData()
    .then(data => {

        let records = [];

        if (data.allWishlist) {
            records = data.allWishlist.records;
        }

        const wishlistContainer = document.getElementById("wishlist-records");

        while (wishlistContainer.firstChild) {
            wishlistContainer.removeChild(wishlistContainer.firstChild);
        }

        if (records.length === 0) {
            const message = document.createElement("p");
            message.textContent = "Your wishlist is empty.";
            wishlistContainer.appendChild(message);
            return;
        }

        records.forEach((record, index) => {

            const link = createRecordCard(
                record,
                "vinyl.html?source=wishlist&record=" + index
            );

            wishlistContainer.appendChild(link);
        });

    })
    .catch(error => {
        console.error("Could not load wishlist:", error);

        const wishlistContainer = document.getElementById("wishlist-records");
        wishlistContainer.textContent =
            "Could not load your wishlist. Please try again.";
    });