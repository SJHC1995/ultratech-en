package com.halfsword.ultratech.content;

public enum CircuitComponent {
    BLANK_WAFER("blank_wafer", "Blank Wafer", "Blank Wafer", 0),
    ETCHED_WAFER("etched_wafer", "Etched Wafer", "Etched Wafer", 0),
    CPU("cpu", "Processor Unit", "Processor Unit", 0),
    RAM("ram", "Memory Chip", "Memory Chip", 0),
    IO("io", "I/O Chip", "I/O Chip", 0),
    GPU("gpu", "Graphics Chip", "Graphics Chip", 0),
    NIC("nic", "Network Chip", "Network Chip", 0),
    CRYPTO("crypto", "Crypto Chip", "Crypto Chip", 0),
    NPU("npu", "Neural Network Chip", "Neural Network Chip", 20),
    QPU("qpu", "Quantum Processor", "Quantum Processor", 25),
    TCP("tcp", "Spacetime Coprocessor", "Spacetime Coprocessor", 28),
    UCC("ucc", "Cosmic Compute Core", "Cosmic Compute Core", 30);

    private final String suffix;
    private final String enName;
    private final String zhName;
    private final int introducedStage;

    CircuitComponent(String suffix, String enName, String zhName, int introducedStage) {
        this.suffix = suffix;
        this.enName = enName;
        this.zhName = zhName;
        this.introducedStage = introducedStage;
    }

    public String suffix() {
        return suffix;
    }

    public String itemName(CircuitTier tier) {
        return tier.id() + "_" + suffix;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }

    public int introducedStage() {
        return introducedStage;
    }
}
