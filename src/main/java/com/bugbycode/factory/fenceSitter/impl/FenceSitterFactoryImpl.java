package com.bugbycode.factory.fenceSitter.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.bugbycode.factory.fenceSitter.FenceSitterFactory;
import com.bugbycode.module.AutoClosePosition;
import com.bugbycode.module.DualSidePositionStatus;
import com.bugbycode.module.FibCode;
import com.bugbycode.module.FibInfo;
import com.bugbycode.module.Klines;
import com.bugbycode.module.SortType;
import com.bugbycode.module.binance.AutoTrade;
import com.bugbycode.module.binance.AutoTradeType;
import com.bugbycode.module.price.OpenPrice;
import com.bugbycode.module.price.impl.OpenPriceDetails;
import com.bugbycode.module.trading.PositionSide;
import com.util.KlinesComparator;
import com.util.PriceUtil;

public class FenceSitterFactoryImpl implements FenceSitterFactory{

	private List<Klines> list;
	
	private List<Klines> fibAfterKlines;
	
	private FibInfo fibInfo;
	
	private FibInfo childFibInfo;
	
	private List<Klines> list_15m;//十五分钟级别k线 用于补充回撤之后的k线信息
	
	private OpenPrice openPrice;
	
	private AutoTrade autoTrade = AutoTrade.OPEN;
	
	private AutoClosePosition autoClosePosition = AutoClosePosition.OPEN;
	
	private DualSidePositionStatus dualSidePositionStatus = DualSidePositionStatus.CLOSE;
	
	private boolean resetStopLoss = false;
	
	private PositionSide ps_mode = PositionSide.DEFAULT;
	
	public FenceSitterFactoryImpl(List<Klines> list, List<Klines> list_15m, PositionSide ps_mode) {
		this.list = new ArrayList<Klines>();
		this.list_15m = new ArrayList<Klines>();
		this.fibAfterKlines = new ArrayList<Klines>();
		
		if(ps_mode != null) {
			this.ps_mode = ps_mode; 
		}
		if(!CollectionUtils.isEmpty(list_15m)) {
			this.list_15m.addAll(list_15m);
		}
		if(!CollectionUtils.isEmpty(list)) {
			this.list.addAll(list);
		}
		this.init(true);
	}
	
	private void init(boolean first_init) {
		if(list.size() < 99 || CollectionUtils.isEmpty(list_15m) || this.ps_mode == PositionSide.DEFAULT) {
			return;
		}
		
		KlinesComparator kc = new KlinesComparator(SortType.ASC);
		this.list.sort(kc);
		this.list_15m.sort(kc);
		
		this.fibAfterKlines = new ArrayList<Klines>();

		PositionSide market_ps = PositionSide.DEFAULT;
		
		double openPriceValue = 0;
		double hitPrice = 0;
		
		for(int index = list.size() - 1; index > 0; index--) {
			Klines current = list.get(index);
			Klines parent = list.get(index - 1);
			
			if((market_ps == PositionSide.LONG && PriceUtil.verifyDeclining_v28(current, parent))
					|| (market_ps == PositionSide.SHORT && PriceUtil.verifyPowerful_v28(current, parent))) {
				break;
			}
			
			if(PriceUtil.verifyPowerful_v28(current, parent)) {
				market_ps = PositionSide.LONG;
				hitPrice = current.getBodyLowPriceDoubleValue();
				
				if(openPriceValue == 0 || hitPrice > openPriceValue) {
					openPriceValue = hitPrice;
				}
			} else if(PriceUtil.verifyDeclining_v28(current, parent)) {
				market_ps = PositionSide.SHORT;
				hitPrice = current.getBodyHighPriceDoubleValue();
				
				if(openPriceValue == 0 || hitPrice < openPriceValue) {
					openPriceValue = hitPrice;
				}
			}
			
		}
		
		if(openPriceValue == 0) {
			return;
		}
		
		Klines last_15m = PriceUtil.getLastKlines(list_15m);
		double stopLossLen = last_15m.getHighPriceDoubleValue() - last_15m.getLowPriceDoubleValue();
		double stopLossLimit = ps_mode == PositionSide.LONG ? openPriceValue - stopLossLen : openPriceValue + stopLossLen;
		stopLossLimit = PriceUtil.formatDoubleDecimalValue(stopLossLimit, last_15m.getDecimalNum());
		
		addPrices(new OpenPriceDetails(FibCode.FIB618, openPriceValue, stopLossLimit, AutoTradeType.FENCE_SITTER));
	}
	
	private void addPrices(OpenPrice price) {
		if(price.getCode().gte(FibCode.FIB236)) {
			price.setResetStopLoss(resetStopLoss);
			price.setAutoTrade(autoTrade);
			price.setAutoClosePosition(autoClosePosition);
			price.setChildFibInfo(childFibInfo);
			price.setDualSidePositionStatus(dualSidePositionStatus);
			openPrice = price;
		}
	}
	
	@Override
	public FibInfo getFibInfo() {
		return fibInfo;
	}

	@Override
	public List<Klines> getFibAfterKlines() {
		return fibAfterKlines;
	}

	@Override
	public OpenPrice getOpenPrice() {
		return openPrice;
	}

	@Override
	public boolean isLong() {
		boolean result = false;
		if(openPrice != null && ps_mode == PositionSide.LONG) {
			result = true;
		}
		return result;
	}
	
	@Override
	public boolean isShort() {
		boolean result = false;
		if(openPrice != null && ps_mode == PositionSide.SHORT) {
			result = true;
		}
		return result;
	}
	
}
