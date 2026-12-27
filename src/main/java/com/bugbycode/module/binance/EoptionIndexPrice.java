package com.bugbycode.module.binance;

/**
 * 期权标的指数价格
 */
public class EoptionIndexPrice {

	private String indexPrice;//指数价格
	
	private long time;

	public String getIndexPrice() {
		return indexPrice;
	}
	
	public double getIndexPriceDoubleValue() {
		return Double.valueOf(indexPrice);
	}

	public void setIndexPrice(String indexPrice) {
		this.indexPrice = indexPrice;
	}

	public long getTime() {
		return time;
	}

	public void setTime(long time) {
		this.time = time;
	}

	@Override
	public String toString() {
		return "EoptionIndexPrice [indexPrice=" + indexPrice + ", time=" + time + "]";
	}
	
}
