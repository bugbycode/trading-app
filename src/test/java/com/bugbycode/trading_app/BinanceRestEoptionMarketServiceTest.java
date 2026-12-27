package com.bugbycode.trading_app;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.bugbycode.binance.module.eoptions.EoptionSide;
import com.bugbycode.binance.trade.rest.BinanceRestEoptionMarketService;
import com.bugbycode.config.AppConfig;
import com.bugbycode.module.binance.EoptionIndexPrice;
import com.bugbycode.module.binance.EoptionOpenInterest;
import com.util.DateFormatUtil;

@SpringBootTest
public class BinanceRestEoptionMarketServiceTest {

	private final Logger logger = LogManager.getLogger(BinanceRestEoptionMarketServiceTest.class);
	
	@Autowired
	private BinanceRestEoptionMarketService binanceRestEoptionMarketService;
	
	@BeforeEach
	public void befor() {
		AppConfig.DEBUG = true;
		System.setProperty("https.proxyHost", "127.0.0.1");
		System.setProperty("https.proxyPort", "10808");
	}
	
	@Test
	public void testGetEoptionOpenInterest() {
		Date friDay = DateFormatUtil.getDateOfWeek(Calendar.FRIDAY);
		List<EoptionOpenInterest> list = binanceRestEoptionMarketService.getEoptionOpenInterest("BTC", DateFormatUtil.format_yymmdd(friDay));
		for(EoptionOpenInterest eoi : list) {
			logger.info(eoi);
			logger.info("{}, {}, {}, {}", eoi.getBaseAsset(), eoi.getExpiryDay(), eoi.getStrikePrice(), eoi.getSide());
		}
	}
	
	@Test
	public void testGetEoptionIndexPrice() {
		EoptionIndexPrice price = binanceRestEoptionMarketService.getIndexPrice("BTCUSDT");
		logger.info(price);
	}
	
	@Test
	public void testGetMasterEoptionSide() {
		Date friDay = DateFormatUtil.getDateOfWeek(Calendar.FRIDAY);
		String exDay = DateFormatUtil.format_yymmdd(friDay);
		exDay = "270129";
		List<EoptionOpenInterest> list = binanceRestEoptionMarketService.getEoptionOpenInterest("BTC", exDay);
		EoptionIndexPrice price = binanceRestEoptionMarketService.getIndexPrice("BTCUSDT");
		EoptionSide side = binanceRestEoptionMarketService.getMasterEoptionSide(price, list);
		logger.info(side);
	}
}
