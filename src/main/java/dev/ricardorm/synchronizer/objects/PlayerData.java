package dev.ricardorm.synchronizer.objects;

public class PlayerData {

    private String uuid;
    private String name;
    private String server;
    private String location;
    private byte[] inventory;
    private byte[] armor;
    private byte[] offhand;
    private byte[] enderChest;
    private double health;
    private int food;
    private float saturation;
    private double absorption;
    private float experience;
    private int experienceLevel;
    private byte[] potionEffects;
    private PlayerStatsDto stats;
    private long lastUpdate;

    public PlayerData() {
        // Constructor para MongoDB
    }

    public PlayerData(String uuid, String name, String server, String location, byte[] inventory, byte[] armor, byte[] offhand,
                      byte[] enderChest, double health, int food, float saturation, double absorption, float experience,
                      int experienceLevel, byte[] potionEffects, PlayerStatsDto stats) {
        this.uuid = uuid;
        this.name = name;
        this.server = server;
        this.location = location;
        this.inventory = inventory;
        this.armor = armor;
        this.offhand = offhand;
        this.enderChest = enderChest;
        this.health = health;
        this.food = food;
        this.saturation = saturation;
        this.absorption = absorption;
        this.experience = experience;
        this.experienceLevel = experienceLevel;
        this.potionEffects = potionEffects;
        this.stats = stats;
        lastUpdate = System.currentTimeMillis();
    }

    public String getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public String getServer() {
        return server;
    }

    public String getLocation() {
        return location;
    }

    public byte[] getInventory() {
        return inventory;
    }

    public byte[] getArmor() {
        return armor;
    }

    public byte[] getOffhand() {
        return offhand;
    }

    public byte[] getEnderChest() {
        return enderChest;
    }

    public double getHealth() {
        return health;
    }

    public int getFood() {
        return food;
    }

    public float getSaturation() {
        return saturation;
    }

    public double getAbsorption() {
        return absorption;
    }

    public float getExperience() {
        return experience;
    }

    public int getExperienceLevel() {
        return experienceLevel;
    }

    public byte[] getPotionEffects() {
        return potionEffects;
    }

    public PlayerStatsDto getStats() {
        return stats;
    }

    public long getLastUpdate() {
        return lastUpdate;
    }

    public boolean hasInventory() {
        return inventory != null;
    }

    public boolean hasArmor() {
        return armor != null;
    }

    public boolean hasOffhand() {
        return offhand != null;
    }

    public boolean hasEnderChest() {
        return enderChest != null;
    }

    public boolean hasHealth() {
        return health > 0;
    }

    public boolean hasFood() {
        return food != 1;
    }

    public boolean hasSaturation() {
        return saturation != 1;
    }

    public boolean hasAbsorption() {
        return absorption != 1;
    }

    public boolean hasExperience() {
        return experience != 1;
    }

    public boolean hasExperienceLevel() {
        return experienceLevel != 1;
    }

    public boolean hasPotionEffects() {
        return potionEffects != null;
    }

    public boolean hasStats() {
        return stats != null;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setInventory(byte[] inventory) {
        this.inventory = inventory;
    }

    public void setArmor(byte[] armor) {
        this.armor = armor;
    }

    public void setOffhand(byte[] offhand) {
        this.offhand = offhand;
    }

    public void setEnderChest(byte[] enderChest) {
        this.enderChest = enderChest;
    }

    public void setHealth(double health) {
        this.health = health;
    }

    public void setFood(int food) {
        this.food = food;
    }

    public void setSaturation(float saturation) {
        this.saturation = saturation;
    }

    public void setAbsorption(double absorption) {
        this.absorption = absorption;
    }

    public void setExperience(float experience) {
        this.experience = experience;
    }

    public void setExperienceLevel(int experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public void setPotionEffects(byte[] potionEffects) {
        this.potionEffects = potionEffects;
    }

    public void setStats(PlayerStatsDto stats) {
        this.stats = stats;
    }

    public void setLastUpdate(long lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

}
