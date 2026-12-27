package com.bugbycode.module.binance;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;

import com.util.PriceUtil;

/**
 * 交易对交易规则
 */
public class SymbolExchangeInfo {

	@Id
	private String id;
	
	private String symbol;//交易对
	
	private String pair;//标的交易对
	
	private ContractStatus status;//交易对状态
	
	private String baseAsset;// 标的资产
	
	private String quoteAsset;//报价资产
	
	private String marginAsset;//保证金资产
	
	private ContractType contractType;//合约类型
	
	private double lot_stepSize;// 市价订单最小数量间隔
	
	private double lot_minQty;//数量下限, 最小数量
	
	private double lot_maxQty;//数量上限, 最大数量
	
	private double lot_market_stepSize;// 市价订单最小价格间隔
	
	private double lot_market_minQty;//数量下限, 最小数量
	
	private double lot_market_maxQty;//数量上限, 最大数量
	
	private double min_notional;//最小名义价值
	
	private String tickSize;//订单最小价格间隔
	
	private String side;//期权交易方向 CALL/PUT
	
	private int priceScale;//期权价格精度
	
	private String underlying;//期权合约底层资产
	
	private int unit;//合约单位, 单一合约代表的底层资产数量
	
	private String strikePrice;//行权价
	
	private long expiryDate;//到期时间

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getPair() {
		return pair;
	}

	public void setPair(String pair) {
		this.pair = pair;
	}

	public ContractStatus getStatus() {
		return status;
	}

	public void setStatus(ContractStatus status) {
		this.status = status;
	}

	public String getBaseAsset() {
		return baseAsset;
	}

	public void setBaseAsset(String baseAsset) {
		this.baseAsset = baseAsset;
	}

	public String getQuoteAsset() {
		return quoteAsset;
	}

	public void setQuoteAsset(String quoteAsset) {
		this.quoteAsset = quoteAsset;
	}

	public String getMarginAsset() {
		return marginAsset;
	}

	public void setMarginAsset(String marginAsset) {
		this.marginAsset = marginAsset;
	}

	public ContractType getContractType() {
		return contractType;
	}

	public void setContractType(ContractType contractType) {
		this.contractType = contractType;
	}

	public double getLot_stepSize() {
		return lot_stepSize;
	}

	public void setLot_stepSize(double lot_stepSize) {
		this.lot_stepSize = lot_stepSize;
	}

	public double getLot_minQty() {
		return lot_minQty;
	}

	public void setLot_minQty(double lot_minQty) {
		this.lot_minQty = lot_minQty;
	}

	public double getLot_maxQty() {
		return lot_maxQty;
	}

	public void setLot_maxQty(double lot_maxQty) {
		this.lot_maxQty = lot_maxQty;
	}

	public double getLot_market_stepSize() {
		return lot_market_stepSize;
	}

	public void setLot_market_stepSize(double lot_market_stepSize) {
		this.lot_market_stepSize = lot_market_stepSize;
	}

	public double getLot_market_minQty() {
		return lot_market_minQty;
	}

	public void setLot_market_minQty(double lot_market_minQty) {
		this.lot_market_minQty = lot_market_minQty;
	}

	public double getLot_market_maxQty() {
		return lot_market_maxQty;
	}

	public void setLot_market_maxQty(double lot_market_maxQty) {
		this.lot_market_maxQty = lot_market_maxQty;
	}

	public double getMin_notional() {
		return min_notional;
	}

	public void setMin_notional(double min_notional) {
		this.min_notional = min_notional;
	}
	
	public String getTickSize() {
		return tickSize;
	}

	public void setTickSize(String tickSize) {
		this.tickSize = tickSize;
	}

	public String getSide() {
		return side;
	}

	public void setSide(String side) {
		this.side = side;
	}

	public int getPriceScale() {
		return priceScale;
	}

	public void setPriceScale(int priceScale) {
		this.priceScale = priceScale;
	}

	public String getUnderlying() {
		return underlying;
	}

	public void setUnderlying(String underlying) {
		this.underlying = underlying;
	}

	public int getUnit() {
		return unit;
	}

	public void setUnit(int unit) {
		this.unit = unit;
	}

	public String getStrikePrice() {
		return strikePrice;
	}

	public void setStrikePrice(String strikePrice) {
		this.strikePrice = strikePrice;
	}

	public long getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(long expiryDate) {
		this.expiryDate = expiryDate;
	}

	public int getDecimalNum() {
		if(contractType == ContractType.E_OPTIONS) {
			return this.priceScale;
		} else {
			char[] arr = this.tickSize.toCharArray();
			int index = arr.length - 1;
			for(; index >= 0; index--) {
				if(arr[index] != '0') {
					break;
				}
			}
			
			return new BigDecimal(tickSize.substring(0, index + 1)).scale();
		}
	}
	
	/**
	 * 限价单最小下单数量
	 * @param currentPrice 当前价格
	 * @return
	 */
	public double getMinQuantity(double currentPrice) {
		double baseQuantity = this.min_notional / currentPrice;
		
		double remainder = baseQuantity % this.lot_stepSize;
		
		double quantity = baseQuantity - remainder;
		
		if(remainder > 0) {
			quantity += this.lot_stepSize;
		}
		
		return quantity;
	}
	
	/**
	 * 市价单最小下单数量
	 * @param currentPrice 当前价格
	 * @return
	 */
	public String getMarketMinQuantity(double currentPrice) {
		double baseQuantity = this.min_notional / currentPrice;
		
		double remainder = baseQuantity % this.lot_market_stepSize;
		
		double quantity = baseQuantity - remainder;
		
		if(remainder > 0) {
			quantity += this.lot_market_stepSize;
		}
		int decimalPoint = new BigDecimal(String.valueOf(Double.valueOf(this.lot_market_stepSize))).scale();
		
		return PriceUtil.formatDoubleDecimal(quantity, decimalPoint);
	}
}
