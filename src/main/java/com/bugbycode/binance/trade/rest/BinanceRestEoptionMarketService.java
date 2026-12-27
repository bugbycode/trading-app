package com.bugbycode.binance.trade.rest;

import java.util.List;

import com.bugbycode.binance.module.eoptions.EoptionSide;
import com.bugbycode.module.binance.EoptionIndexPrice;
import com.bugbycode.module.binance.EoptionOpenInterest;

/**
 * 币安期权行情接口
 */
public interface BinanceRestEoptionMarketService {

	/**
	 * 根据标的资产和到期日获取期权持仓量
	 * @param underlyingAsset 标的资产 如：BTC/ETH/BNB
	 * @param expiration 到期日 如：270101
	 * @return
	 */
	public List<EoptionOpenInterest> getEoptionOpenInterest(String underlyingAsset, String expiration);
	
	/**
	 * 根据标的资产获取标的指数价格
	 * @param underlying 标的资产 如：BTCUSDT
	 * @return
	 */
	public EoptionIndexPrice getIndexPrice(String underlying);
	
	/**
	 * 获取主力交易方向
	 * 
	 * @param indexPrice
	 * @param list
	 * @return
	 */
	public EoptionSide getMasterEoptionSide(EoptionIndexPrice indexPrice, List<EoptionOpenInterest> list);
}
