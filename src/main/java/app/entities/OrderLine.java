package app.entities;

public class OrderLine {

    private int weaponId;
    private int materialId;
    private int quantity;
    private String weaponName;
    private String materialName;
    private int price;

    public OrderLine(int weaponId, int materialId, int quantity, String weaponName, String materialName, int price) {
        this.weaponId = weaponId;
        this.materialId = materialId;
        this.quantity = quantity;
        this.weaponName = weaponName;
        this.materialName = materialName;
        this.price = price;
    }

    public int getWeaponId() {
        return weaponId;
    }

    public int getMaterialId() {
        return materialId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getWeaponName() {
        return weaponName;
    }

    public String getMaterialName() {
        return materialName;
    }

    public int getPrice() {
        return price;
    }

}