document.addEventListener("DOMContentLoaded", async () => {
    const unitSelect = document.getElementById("unitCode");
    const checkInInput = document.getElementById("checkIn");
    const checkOutInput = document.getElementById("checkOut");
    const getQuoteBtn = document.getElementById("getQuoteBtn");
    const quoteBox = document.getElementById("quoteResult");
    const bookingForm = document.getElementById("bookingForm");
    const confirmationBanner = document.getElementById("confirmationBanner");
    const errorBanner = document.getElementById("errorBanner");

    // Default dates: tomorrow -> +2 days
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(today.getDate() + 1);
    const dayAfter = new Date(today);
    dayAfter.setDate(today.getDate() + 3);
    checkInInput.value = tomorrow.toISOString().split("T")[0];
    checkOutInput.value = dayAfter.toISOString().split("T")[0];

    function showError(msg) {
        errorBanner.textContent = msg;
        errorBanner.classList.remove("hidden");
        confirmationBanner.classList.add("hidden");
    }

    function showSuccess(msg) {
        confirmationBanner.textContent = msg;
        confirmationBanner.classList.remove("hidden");
        errorBanner.classList.add("hidden");
    }

    try {
        const res = await fetch("/api/inventory");
        const units = await res.json();
        units.forEach(u => {
            const opt = document.createElement("option");
            opt.value = u.unitCode;
            opt.textContent = `${u.name} (${u.category}) - Base $${u.baseRate}`;
            unitSelect.appendChild(opt);
        });
    } catch (e) {
        showError("Failed to load inventory.");
    }

    getQuoteBtn.addEventListener("click", async () => {
        errorBanner.classList.add("hidden");
        const params = new URLSearchParams({
            unitCode: unitSelect.value,
            checkIn: checkInInput.value,
            checkOut: checkOutInput.value
        });
        const res = await fetch(`/api/pricing/quote?${params.toString()}`);
        const data = await res.json();
        if (!res.ok) {
            quoteBox.classList.add("hidden");
            showError(data.error || "Unable to calculate quote.");
            return;
        }
        document.getElementById("quoteUnitName").textContent = data.unitName;
        document.getElementById("quoteNightlyRate").textContent = Number(data.dynamicNightlyRate).toFixed(2);
        document.getElementById("quoteBaseRate").textContent = Number(data.baseRate).toFixed(2);
        document.getElementById("quoteNights").textContent = data.nights;
        document.getElementById("quoteTotalPrice").textContent = Number(data.totalPrice).toFixed(2);
        document.getElementById("quoteAvailable").textContent = data.availableUnits;
        document.getElementById("quoteRules").textContent =
            data.appliedRules.length > 0 ? data.appliedRules.join(", ") : "BASE_RATE";
        quoteBox.classList.remove("hidden");
    });

    bookingForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const payload = {
            unitCode: unitSelect.value,
            guestName: document.getElementById("guestName").value,
            guestEmail: document.getElementById("guestEmail").value,
            checkInDate: checkInInput.value,
            checkOutDate: checkOutInput.value,
            unitsBooked: parseInt(document.getElementById("unitsBooked").value, 10)
        };
        const res = await fetch("/api/bookings", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            showError(data.error || "Booking failed.");
            return;
        }
        showSuccess(`Booking confirmed! ID #${data.id} | Total: $${Number(data.totalPrice).toFixed(2)} | Status: ${data.status}`);
    });
});
