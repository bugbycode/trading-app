package com.bugbycode.module.binance;

import com.bugbycode.binance.module.eoptions.EoptionSide;

/**
 * 期权持仓量
 */
public class EoptionOpenInterest {

	private String symbol;//交易对
	
	private String sumOpenInterest;//持仓量
	
	private String sumOpenInterestUsd;//持仓量（USD）
	
	private long timestamp;

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getSumOpenInterest() {
		return sumOpenInterest;
	}
	
	public double getSumOpenInterestDoubleValue() {
		return Double.valueOf(sumOpenInterest);
	}

	public void setSumOpenInterest(String sumOpenInterest) {
		this.sumOpenInterest = sumOpenInterest;
	}

	public String getSumOpenInterestUsd() {
		return sumOpenInterestUsd;
	}

	public void setSumOpenInterestUsd(String sumOpenInterestUsd) {
		this.sumOpenInterestUsd = sumOpenInterestUsd;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
	
	/**
	 * 标的资产 如：BTC/ETH/BNB
	 * @return
	 */
	public String getBaseAsset() {
		return this.symbol.split("-")[0];
	}
	
	/**
	 * 行权日期 如：270101
	 * @return
	 */
	public String getExpiryDay() {
		return this.symbol.split("-")[1];
	}
	
	/**
	 * 行权价
	 * @return
	 */
	public String getStrikePrice() {
		return this.symbol.split("-")[2];
	}
	
	public double getStrikePriceDoubleValue() {
		return Double.valueOf(getStrikePrice());
	}
	
	/**
	 * 期权交易方向
	 * @return
	 */
	public String getSide() {
		return this.symbol.split("-")[3];
	}
	
	/**
	 * 期权交易方向
	 * @return
	 */
	public EoptionSide getEoptionSide() {
		return EoptionSide.parse(getSide());
	}

	@Override
	public String toString() {
		return "EoptionOpenInterest [symbol=" + symbol + ", sumOpenInterest=" + sumOpenInterest
				+ ", sumOpenInterestUsd=" + sumOpenInterestUsd + ", timestamp=" + timestamp + "]";
	}
}
