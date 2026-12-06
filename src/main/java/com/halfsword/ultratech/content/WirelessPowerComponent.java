package com.halfsword.ultratech.content;

public enum WirelessPowerComponent {
    HUB("wireless_power_hub", "Wireless Power Hub", "Wireless Power Hub", 13, 250_000, 20_000, 0, "same_dimension"),
    RELAY("power_relay_station", "Power Relay Station", "Power Relay Station", 22, 500_000, 80_000, 15, "cross_dimension"),
    CARD_READER("card_reader", "Card Reader", "Card Reader", 13, 64_000, 1_000, 0, "card_log"),
    CHARGING_PLATE("wireless_charging_plate", "Wireless Charging Plate", "Wireless Charging Plate", 13, 120_000, 8_000, 5, "local_plate"),
    ENERGY_REQUEST_TERMINAL("wireless_energy_request_terminal", "Wireless Energy Request Terminal", "Wireless Energy Request Terminal", 18, 64_000, 16_000, 0, "network_request"),
    POWER_BROADCAST_TERMINAL("power_broadcast_terminal", "Power Broadcast Terminal", "Power Broadcast Terminal", 18, 128_000, 32_000, 0, "network_broadcast"),
    POWER_NETWORK_INPUT_TERMINAL("power_network_input_terminal", "Power Network Input Terminal", "Power Network Input Terminal", 18, 1_000_000, 120_000, 0, "wired_input"),
    ENERGY_RECEIVER_L1("wireless_energy_receiver_l1", "L1 Wireless Energy Receiver", "L1 Wireless Energy Receiver", 18, 100_000, 100, 0, "receiver_node"),
    ENERGY_RECEIVER_L2("wireless_energy_receiver_l2", "L2 Wireless Energy Receiver", "L2 Wireless Energy Receiver", 19, 300_000, 300, 0, "receiver_node"),
    ENERGY_RECEIVER_L3("wireless_energy_receiver_l3", "L3 Wireless Energy Receiver", "L3 Wireless Energy Receiver", 20, 1_000_000, 1_000, 0, "receiver_node"),
    ENERGY_RECEIVER_L4("wireless_energy_receiver_l4", "L4 Wireless Energy Receiver", "L4 Wireless Energy Receiver", 23, 5_000_000, 5_000, 0, "receiver_node");

    private final String id;
    private final String enName;
    private final String zhName;
    private final int stage;
    private final int capacity;
    private final int transfer;
    private final int lossPercent;
    private final String rangeKey;

    WirelessPowerComponent(String id, String enName, String zhName, int stage, int capacity, int transfer, int lossPercent, String rangeKey) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.stage = stage;
        this.capacity = capacity;
        this.transfer = transfer;
        this.lossPercent = lossPercent;
        this.rangeKey = rangeKey;
    }

    public String id() { return id; }
    public String enName() { return enName; }
    public String zhName() { return zhName; }
    public int stage() { return stage; }
    public int capacity() { return capacity; }
    public int transfer() { return transfer; }
    public int lossPercent() { return lossPercent; }
    public String rangeKey() { return "wireless_range.ultratech." + rangeKey; }
    public String blockName() { return id; }
    public boolean isEnergyNetworkTerminal() {
        return this == ENERGY_REQUEST_TERMINAL || this == POWER_BROADCAST_TERMINAL || this == POWER_NETWORK_INPUT_TERMINAL || isEnergyReceiver();
    }
    public boolean isEnergyReceiver() {
        return this == ENERGY_RECEIVER_L1 || this == ENERGY_RECEIVER_L2 || this == ENERGY_RECEIVER_L3 || this == ENERGY_RECEIVER_L4;
    }
}
