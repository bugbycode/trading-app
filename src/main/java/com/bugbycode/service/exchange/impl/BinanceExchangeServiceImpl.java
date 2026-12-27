package com.bugbycode.service.exchange.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bugbycode.binance.module.eoptions.EoptionContracts;
import com.bugbycode.config.AppConfig;
import com.bugbycode.module.binance.ContractStatus;
import com.bugbycode.module.binance.ContractType;
import com.bugbycode.module.binance.SymbolExchangeInfo;
import com.bugbycode.service.exchange.BinanceExchangeService;

@Service("binanceExchangeService")
public class BinanceExchangeServiceImpl implements BinanceExchangeService {

	private final Logger logger = LogManager.getLogger(BinanceExchangeServiceImpl.class);
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Override
	public List<SymbolExchangeInfo> exchangeInfo() {
		long now = new Date().getTime();
		List<SymbolExchangeInfo> pairs = new ArrayList<SymbolExchangeInfo>();
		//
		String resultStr = restTemplate.getForObject(AppConfig.REST_BASE_URL + "/fapi/v1/exchangeInfo", String.class);
		JSONObject result = new JSONObject(resultStr);
		if(result.has("symbols")) {
			JSONArray symbolJsonArray = result.getJSONArray("symbols");
			symbolJsonArray.forEach(item -> {
				if(item instanceof JSONObject) {
					JSONObject symbolJson = (JSONObject) item;
					String contractType = symbolJson.getString("contractType");
					String statusStr = symbolJson.getString("status");
					String symbol = symbolJson.getString("symbol");
					String pair = symbolJson.getString("pair");
					String baseAsset = symbolJson.getString("baseAsset");
					String quoteAsset = symbolJson.getString("quoteAsset");
					String marginAsset = symbolJson.getString("marginAsset");
					
					//long onboardDate = symbolJson.getLong("onboardDate");
					long deliveryDate = symbolJson.getLong("deliveryDate");
					JSONArray filters = symbolJson.getJSONArray("filters");
					
					ContractType type = ContractType.resolve(contractType);
					ContractStatus status = ContractStatus.resolve(statusStr);
					
					//交割到期/即将下架天数
					long deliveryDay = (deliveryDate - now) / 1000 / 60 / 60 / 24;
					
					/*if(status == ContractStatus.TRADING && deliveryDay < 1000) {
						logger.info("{}交易对{}天后交割或下架", symbol, deliveryDay);
					}*/
					
					if(type == ContractType.PERPETUAL && status == ContractStatus.TRADING && marginAsset.equals("USDT") && deliveryDay > 30) {
						
						SymbolExchangeInfo info = new SymbolExchangeInfo();
						info.setSymbol(symbol);
						info.setPair(pair);
						info.setContractType(type);
						info.setStatus(status);
						info.setBaseAsset(baseAsset);
						info.setQuoteAsset(quoteAsset);
						info.setMarginAsset(marginAsset);
						
						filters.forEach(filter -> {
							JSONObject f = (JSONObject) filter;
							String filterType = f.getString("filterType");
							if("LOT_SIZE".equals(filterType)) {//限价单交易规则
								info.setLot_stepSize(f.getDouble("stepSize"));
								info.setLot_minQty(f.getDouble("minQty"));
								info.setLot_maxQty(f.getDouble("maxQty"));
							} else if("MARKET_LOT_SIZE".equals(filterType)) {//市价单交易规则
								info.setLot_market_stepSize(f.getDouble("stepSize"));
								info.setLot_market_minQty(f.getDouble("minQty"));
								info.setLot_market_maxQty(f.getDouble("maxQty"));
							} else if("MIN_NOTIONAL".equals(filterType)) {//最小名义价值
								info.setMin_notional(f.getDouble("notional"));
							} else if("PRICE_FILTER".equals(filterType)) {// 订单最小价格间隔
								info.setTickSize(f.getString("tickSize"));
							}
						});
						
						AppConfig.SYMBOL_EXCHANGE_INFO.put(symbol, info);
						
						pairs.add(info);
					}
				}
			});
		}
		
		logger.debug(resultStr);
		logger.debug(pairs);
		return pairs;
	}

	@Override
	public List<EoptionContracts> eOptionsExchangeInfo() {
		List<EoptionContracts> list = new ArrayList<EoptionContracts>();
		String resultStr = restTemplate.getForObject(AppConfig.EOPTIONS_BASE_URL + "/eapi/v1/exchangeInfo", String.class);
		JSONObject result = new JSONObject(resultStr);
		if(result.has("optionContracts")) {
			JSONArray arr = result.getJSONArray("optionContracts");
			arr.forEach(item -> {
				if(item instanceof JSONObject) {
					JSONObject o = (JSONObject) item;
					list.add(EoptionContracts.parse(o));
				}
			});
		}
		return list;
	}

	@Override
	public List<SymbolExchangeInfo> eOptionsExchangeInfoSymbol() {
		List<SymbolExchangeInfo> list = new ArrayList<SymbolExchangeInfo>();
		String resultStr = restTemplate.getForObject(AppConfig.EOPTIONS_BASE_URL + "/eapi/v1/exchangeInfo", String.class);
		JSONObject result = new JSONObject(resultStr);
		if(result.has("optionSymbols")) {
			JSONArray arr = result.getJSONArray("optionSymbols");
			arr.forEach(item -> {
				if(item instanceof JSONObject) {
					
					SymbolExchangeInfo info = new SymbolExchangeInfo();
					
					JSONObject symbolJson = (JSONObject) item;
					String symbol = symbolJson.getString("symbol");
					String statusStr = symbolJson.getString("status");
					int priceScale = symbolJson.getInt("priceScale");
					String side = symbolJson.getString("side");
					ContractType type = ContractType.E_OPTIONS;
					ContractStatus status = ContractStatus.resolve(statusStr);
					String underlying = symbolJson.getString("underlying");
					int unit = symbolJson.getInt("unit");
					String strikePrice = symbolJson.getString("strikePrice");
					long expiryDate = symbolJson.getLong("expiryDate");
					
					
					if(status == ContractStatus.TRADING) {
						
						info.setSymbol(symbol);
						info.setStatus(status);
						info.setContractType(type);
						info.setPriceScale(priceScale);
						info.setSide(side);
						info.setUnderlying(underlying);
						info.setUnit(unit);
						info.setStrikePrice(strikePrice);
						info.setExpiryDate(expiryDate);
						
						JSONArray filters = symbolJson.getJSONArray("filters");
						filters.forEach(filter -> {
							JSONObject f = (JSONObject) filter;
							String filterType = f.getString("filterType");
							if("LOT_SIZE".equals(filterType)) {//限价单交易规则
								info.setLot_stepSize(f.getDouble("stepSize"));
								info.setLot_minQty(f.getDouble("minQty"));
								info.setLot_maxQty(f.getDouble("maxQty"));
								
								info.setLot_market_stepSize(f.getDouble("stepSize"));
								info.setLot_market_minQty(f.getDouble("minQty"));
								info.setLot_market_maxQty(f.getDouble("maxQty"));
								
								info.setTickSize(f.getString("stepSize"));
								
							}
							
							info.setMin_notional(5);
						});
						
						AppConfig.SYMBOL_EXCHANGE_INFO.put(symbol, info);
						
						list.add(info);
					}
					
				}
			});
		}
 		return list;
	}

	@Override
	public List<SymbolExchangeInfo> exchangeInfoUsd() {
		List<SymbolExchangeInfo> list = new ArrayList<SymbolExchangeInfo>();
		String resultStr = restTemplate.getForObject(AppConfig.DAPI_REST_BASE_URL + "/dapi/v1/exchangeInfo", String.class);
		JSONObject result = new JSONObject(resultStr);
		if(result.has("symbols")) {
			JSONArray symbolJsonArray = result.getJSONArray("symbols");
			symbolJsonArray.forEach(item -> {
				if(item instanceof JSONObject) {
					JSONObject symbolJson = (JSONObject) item;
					String contractType = symbolJson.getString("contractType");
					String statusStr = symbolJson.getString("contractStatus");
					String symbol = symbolJson.getString("symbol");
					String pair = symbolJson.getString("pair");
					String baseAsset = symbolJson.getString("baseAsset");
					String quoteAsset = symbolJson.getString("quoteAsset");
					String marginAsset = symbolJson.getString("marginAsset");
					
					//long deliveryDate = symbolJson.getLong("deliveryDate");
					JSONArray filters = symbolJson.getJSONArray("filters");
					
					ContractType type = ContractType.resolve(contractType);
					ContractStatus status = ContractStatus.resolve(statusStr);
					
					if(status == ContractStatus.TRADING) {
						SymbolExchangeInfo info = new SymbolExchangeInfo();
						info.setSymbol(symbol);
						info.setPair(pair);
						info.setContractType(type);
						info.setStatus(status);
						info.setBaseAsset(baseAsset);
						info.setQuoteAsset(quoteAsset);
						info.setMarginAsset(marginAsset);
						
						filters.forEach(filter -> {
							JSONObject f = (JSONObject) filter;
							String filterType = f.getString("filterType");
							if("LOT_SIZE".equals(filterType)) {//限价单交易规则
								info.setLot_stepSize(f.getDouble("stepSize"));
								info.setLot_minQty(f.getDouble("minQty"));
								info.setLot_maxQty(f.getDouble("maxQty"));
							} else if("MARKET_LOT_SIZE".equals(filterType)) {//市价单交易规则
								info.setLot_market_stepSize(f.getDouble("stepSize"));
								info.setLot_market_minQty(f.getDouble("minQty"));
								info.setLot_market_maxQty(f.getDouble("maxQty"));
							} else if("MIN_NOTIONAL".equals(filterType)) {//最小名义价值
								info.setMin_notional(f.getDouble("notional"));
							} else if("PRICE_FILTER".equals(filterType)) {// 订单最小价格间隔
								info.setTickSize(f.getString("tickSize"));
							}
						});
						AppConfig.COIN_EXCHANGE_INFO.put(info.getSymbol(), info);
						list.add(info);
					}
				}
			});
		}
		return list;
	}

	@Override
	public boolean verifyCoin(String baseAsset) {
		Set<String> keySet = AppConfig.COIN_EXCHANGE_INFO.keySet();
		for(String symbol : keySet) {
			SymbolExchangeInfo info = AppConfig.COIN_EXCHANGE_INFO.get(symbol);
			if(info.getBaseAsset().equals(baseAsset)) {
				return true;
			}
		}
		return false;
	}
}
