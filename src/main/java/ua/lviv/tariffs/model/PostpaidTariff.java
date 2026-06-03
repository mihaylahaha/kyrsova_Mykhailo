package ua.lviv.tariffs.model;

import java.util.UUID;

public class PostpaidTariff extends Tariff {

    private int contractMonths;

    public PostpaidTariff(String name, double monthlyFee, int clients,
                          int minutes, double dataGb, int sms,
                          NetworkType network, int contractMonths) {
        super(name, monthlyFee, clients, minutes, dataGb, sms, network);
        this.contractMonths = contractMonths;
    }

    public PostpaidTariff(UUID id, String name, double monthlyFee, int clients,
                          int minutes, double dataGb, int sms,
                          NetworkType network, int contractMonths) {
        super(id, name, monthlyFee, clients, minutes, dataGb, sms, network);
        this.contractMonths = contractMonths;
    }

    public int getContractMonths() { return contractMonths; }
    public void setContractMonths(int contractMonths) {
        this.contractMonths = contractMonths;
    }

    @Override
    public double effectiveFee() {
        if (contractMonths <= 0) return getMonthlyFee();
        return getMonthlyFee() * 12.0 / contractMonths;
    }

    @Override
    public String toString() {
        return "PostpaidTariff{contractMonths=" + contractMonths + ", base=" + super.toString() + '}';
    }
}
