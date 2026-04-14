const weaponSelect = document.getElementById("weapon");
const materialSelect = document.getElementById("material");
const quantityInput = document.getElementById("quantity");
const linePrice = document.getElementById("line-price");

function updatePrice() {
    const weaponValue = weaponSelect.value;
    const materialValue = materialSelect.value;

    if (weaponValue === "" || materialValue === "") {
        linePrice.textContent = "Pris: 0 g";
        return;
    }

    const weaponPrice = parseInt(
        weaponSelect.options[weaponSelect.selectedIndex].dataset.price
    );

    const materialPrice = parseInt(
        materialSelect.options[materialSelect.selectedIndex].dataset.price
    );

    const quantity = parseInt(quantityInput.value) || 1;

    const total = (weaponPrice + materialPrice) * quantity;

    linePrice.textContent = "Pris: " + total + " g";
}

weaponSelect.addEventListener("change", updatePrice);
materialSelect.addEventListener("change", updatePrice);
quantityInput.addEventListener("input", updatePrice);

updatePrice();




const form = document.querySelector("form");
const message = document.getElementById("cart-message");

form.addEventListener("submit", function (e) {

    e.preventDefault(); // stopper midlertidigt submit

    message.style.display = "block";

    setTimeout(function () {
        form.submit(); // sender formularen efter kort delay
    }, 1200);

});