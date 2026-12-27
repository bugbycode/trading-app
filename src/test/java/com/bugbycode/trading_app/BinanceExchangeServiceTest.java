package com.bugbycode.trading_app;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bugbycode.binance.module.eoptions.EoptionContracts;
import com.bugbycode.config.AppConfig;
import com.bugbycode.module.Inerval;
import com.bugbycode.module.binance.SymbolExchangeInfo;
import com.bugbycode.service.exchange.BinanceExchangeService;
import com.util.CoinPairSet;
import com.util.DateFormatUtil;

@SpringBootTest
public class BinanceExchangeServiceTest {

	private final Logger logger = LogManager.getLogger(BinanceExchangeServiceTest.class);
	
	@Autowired
    private BinanceExchangeService binanceExchangeService;

    @BeforeEach
	public void befor() {
		AppConfig.DEBUG = true;
		System.setProperty("https.proxyHost", "127.0.0.1");
		System.setProperty("https.proxyPort", "10808");
	}
    
    @Test
    public void testExchangeInfo() {
    	List<SymbolExchangeInfo> symbols = binanceExchangeService.exchangeInfo();
    	for(SymbolExchangeInfo info : symbols) {
    		logger.info("{} - {} - {}" , info.getSymbol(), info.getBaseAsset(), info.getMarginAsset());
    	}
    	logger.info("symbol total: {}", symbols.size());
    }
    
    @Test
    public void testCoinSet() {
    	List<SymbolExchangeInfo> symbols = binanceExchangeService.exchangeInfo();
    	for(SymbolExchangeInfo info : symbols) {
    		CoinPairSet set = new CoinPairSet(Inerval.INERVAL_15M);
    		set.add(info);
    		logger.info(set.getStreamName());
    	}
    }
    
    @Test
    public void testEOptionsExchangeInfo() {
    	List<EoptionContracts> list = binanceExchangeService.eOptionsExchangeInfo();
    	for(EoptionContracts ec : list) {
    		logger.info(ec);
    	}
    }
    
    @Test
    public void testDecimalNum() {
    	List<SymbolExchangeInfo> symbols = binanceExchangeService.exchangeInfo();
    	for(SymbolExchangeInfo info : symbols) {
    		logger.info("{} - {}" , info.getSymbol(), info.getTickSize());
    	}
    }
    
    @Test
    public void testEOptionsExchangeInfoSymbol() {
    	List<SymbolExchangeInfo> list = binanceExchangeService.eOptionsExchangeInfoSymbol();
    	for(SymbolExchangeInfo info : list) {
    		/*CoinPairSet set = new CoinPairSet(Inerval.INERVAL_15M);
    		set.add(info);
    		logger.info("{} - {}", info.getUnderlying(), set.getStreamName());*/
    		logger.info("{} - {}", info.getSymbol(), DateFormatUtil.format(info.getExpiryDate()));
    	}
    }
    
    @Test
    public void testExchangeInfoUsd() {
    	List<SymbolExchangeInfo> symbols = binanceExchangeService.exchangeInfoUsd();
    	Set<String> symbolSet = new HashSet<String>();
    	for(SymbolExchangeInfo info : symbols) {
    		logger.info("{} - {} - {}" , info.getSymbol(), info.getBaseAsset(), info.getMarginAsset());
    		symbolSet.add(info.getPair());
    	}
    	logger.info("symbol total: {}", symbolSet.size());
    	logger.info("symbol: {}", symbolSet);
    }
    
    @Test
    public void testVerifyCoin() {
    	String baseAsset = "LTC";
    	binanceExchangeService.exchangeInfoUsd();
    	boolean ver = binanceExchangeService.verifyCoin(baseAsset);
    	logger.info("{} aready coin marklet is {}", baseAsset, ver);
    }
}
