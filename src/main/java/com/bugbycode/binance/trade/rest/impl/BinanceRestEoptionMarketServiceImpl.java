package com.bugbycode.binance.trade.rest.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bugbycode.binance.module.eoptions.EoptionSide;
import com.bugbycode.binance.trade.rest.BinanceRestEoptionMarketService;
import com.bugbycode.config.AppConfig;
import com.bugbycode.module.binance.EoptionIndexPrice;
import com.bugbycode.module.binance.EoptionOpenInterest;

@Service("binanceRestEoptionMarketService")
public class BinanceRestEoptionMarketServiceImpl implements BinanceRestEoptionMarketService {

	private final Logger logger = LogManager.getLogger(BinanceRestEoptionMarketServiceImpl.class);
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Override
	public List<EoptionOpenInterest> getEoptionOpenInterest(String underlyingAsset, String expiration) {
		
		List<EoptionOpenInterest> list = new ArrayList<EoptionOpenInterest>();
		
		String resultStr = restTemplate.getForObject(AppConfig.EOPTIONS_BASE_URL + 
				"/eapi/v1/openInterest?underlyingAsset=" + underlyingAsset + "&expiration=" + expiration, String.class);
		
		logger.debug(resultStr);
		
		JSONArray arr = new JSONArray(resultStr);
		arr.forEach(item -> {
			if(item instanceof JSONObject) {
				JSONObject json = (JSONObject) item;
				EoptionOpenInterest eo = new EoptionOpenInterest();
				eo.setSymbol(json.getString("symbol"));
				eo.setSumOpenInterest(json.getString("sumOpenInterest"));
				eo.setSumOpenInterestUsd(json.getString("sumOpenInterestUsd"));
				eo.setTimestamp(json.getLong("timestamp"));
				list.add(eo);
			}
		});
		return list;
	}

	@Override
	public EoptionIndexPrice getIndexPrice(String underlying) {
		
		EoptionIndexPrice price = new EoptionIndexPrice();
		
		String resultStr = restTemplate.getForObject(AppConfig.EOPTIONS_BASE_URL + 
				"/eapi/v1/index?underlying=" + underlying, String.class);
		
		logger.debug(resultStr);
		
		JSONObject jsonObj = new JSONObject(resultStr);
		price.setIndexPrice(jsonObj.getString("indexPrice"));
		price.setTime(jsonObj.getLong("time"));
		
		return price;
	}

	@Override
	public EoptionSide getMasterEoptionSide(EoptionIndexPrice indexPrice, List<EoptionOpenInterest> list) {
		
		EoptionSide result = EoptionSide.DEFAULT;
		
		double price = indexPrice.getIndexPriceDoubleValue();
		double call_sumOpenInterest = 0;
		double put_sumOpenInterest = 0;
		
		for(EoptionOpenInterest eoi : list) {
			double sumOpenInterest = eoi.getSumOpenInterestDoubleValue();
			if(eoi.getEoptionSide() == EoptionSide.CALL && eoi.getStrikePriceDoubleValue() < price) {
				call_sumOpenInterest += sumOpenInterest;
			} else if(eoi.getEoptionSide() == EoptionSide.PUT && eoi.getStrikePriceDoubleValue() > price) {
				put_sumOpenInterest += sumOpenInterest;
			}
		}
		
		if(call_sumOpenInterest > put_sumOpenInterest) {
			result = EoptionSide.CALL;
		} else if(call_sumOpenInterest < put_sumOpenInterest) {
			result = EoptionSide.PUT;
		}
		
		return result;
	}
}
