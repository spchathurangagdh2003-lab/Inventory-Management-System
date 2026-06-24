function confirmDelete(message) {
    if (message === null || message === "") {
        message = "Are you sure you want to delete this record?";
    }

    return confirm(message);
}

function printPage() {
    window.print();
}

function calculateSaleTotal() {
    var quantity = document.getElementById("quantity");
    var unitPrice = document.getElementById("unitPrice");
    var discount = document.getElementById("discount");
    var totalAmount = document.getElementById("totalAmount");
    var netAmount = document.getElementById("netAmount");

    if (!quantity || !unitPrice || !discount || !totalAmount || !netAmount) {
        return;
    }

    var qty = parseFloat(quantity.value) || 0;
    var price = parseFloat(unitPrice.value) || 0;
    var dis = parseFloat(discount.value) || 0;

    var total = qty * price;
    var net = total - dis;

    totalAmount.value = total.toFixed(2);
    netAmount.value = net.toFixed(2);
}

function validatePositiveNumber(inputId) {
    var input = document.getElementById(inputId);

    if (!input) {
        return true;
    }

    if (parseFloat(input.value) < 0) {
        alert("Value cannot be negative.");
        input.value = "";
        input.focus();
        return false;
    }

    return true;
}

function showMessage(message) {
    alert(message);
}