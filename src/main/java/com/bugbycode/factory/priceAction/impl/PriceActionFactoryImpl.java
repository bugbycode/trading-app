package com.bugbycode.factory.priceAction.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.bugbycode.factory.priceAction.PriceActionFactory;
import com.bugbycode.module.AutoClosePosition;
import com.bugbycode.module.DualSidePositionStatus;
import com.bugbycode.module.FibCode;
import com.bugbycode.module.FibInfo;
import com.bugbycode.module.Klines;
import com.bugbycode.module.MarketSentiment;
import com.bugbycode.module.QuotationMode;
import com.bugbycode.module.SortType;
import com.bugbycode.module.TradeStyle;
import com.bugbycode.module.binance.AutoTrade;
import com.bugbycode.module.binance.AutoTradeType;
import com.bugbycode.module.price.OpenPrice;
import com.bugbycode.module.price.impl.OpenPriceDetails;
import com.util.KlinesComparator;
import com.util.PriceUtil;

/**
 * 价格行为指标接口实现类
 */
public class PriceActionFactoryImpl implements PriceActionFactory{
	
	private List<Klines> list;
	
	private List<Klines> fibAfterKlines;
	
	private FibInfo fibInfo;
	
	private FibInfo childFibInfo;
	
	private List<Klines> list_15m;//十五分钟级别k线 用于补充回撤之后的k线信息
	
	private List<OpenPrice> openPrices;
	
	private AutoTrade autoTrade = AutoTrade.OPEN;
	
	private AutoClosePosition autoClosePosition = AutoClosePosition.OPEN;
	
	private DualSidePositionStatus dualSidePositionStatus = DualSidePositionStatus.CLOSE;
	
	private boolean resetStopLoss = false;
	
	private TradeStyle tradeStyle = TradeStyle.CONSERVATIVE;
	
	public PriceActionFactoryImpl(List<Klines> list, List<Klines> list_15m) {
		this.init(list, list_15m);
	}
	
	private void init(List<Klines> list_, List<Klines> list_15m_) {
		
		this.list = new ArrayList<Klines>();
		this.list_15m = new ArrayList<Klines>();
		this.openPrices = new ArrayList<OpenPrice>();
		this.fibAfterKlines = new ArrayList<Klines>();
		if(!CollectionUtils.isEmpty(list_15m_)) {
			this.list_15m.addAll(list_15m_);
		}
		if(!CollectionUtils.isEmpty(list_)) {
			this.list.addAll(list_);
		}
		
		if(list.size() < 298 || CollectionUtils.isEmpty(list_15m)) {
			return;
		}
		
		KlinesComparator kc = new KlinesComparator(SortType.ASC);
		this.list.sort(kc);
		this.list_15m.sort(kc);
		
		this.openPrices = new ArrayList<OpenPrice>();
		this.fibAfterKlines = new ArrayList<Klines>();

		Klines h_k = null;
		Klines l_k = null;
		for(int index = list.size() - 1, offset = 0; index >= 0 && offset < 299; index--, offset++) {
			Klines current = list.get(index);
			
			if(h_k == null && l_k == null) {
				h_k = current;
				l_k = current;
			} else {
				if(h_k.getHighPriceDoubleValue() < current.getHighPriceDoubleValue()) {
					h_k = current;
				}
				if(l_k.getLowPriceDoubleValue() > current.getLowPriceDoubleValue()) {
					l_k = current;
				}
			}
			
		}
		
		Klines end = null;
		
		if(l_k.lt(h_k)) {//多头行情
			end = h_k;
			this.fibInfo = new FibInfo(l_k.getLowPriceDoubleValue(), h_k.getHighPriceDoubleValue(), l_k.getDecimalNum());
		} else if(h_k.lt(l_k)) {//空头行情
			this.fibInfo = new FibInfo(h_k.getHighPriceDoubleValue(), l_k.getLowPriceDoubleValue(), l_k.getDecimalNum());
			end = l_k;
		}
		
		if(this.fibInfo == null) {
			return;
		}
		
		QuotationMode mode = this.fibInfo.getQuotationMode();
		
		Klines fibAfterKline = PriceUtil.getAfterKlines(end, this.list_15m);
		if(fibAfterKline != null) {
			this.fibAfterKlines = PriceUtil.subList(fibAfterKline, this.list_15m);
		}
		
		if(!CollectionUtils.isEmpty(fibAfterKlines)) {
			
			MarketSentiment ms = new MarketSentiment(fibAfterKlines);
			double openCodeValue = mode == QuotationMode.LONG ? ms.getLowPrice() : ms.getHighPrice();
			
			double fib0Value = fibInfo.getFibValue(FibCode.FIB0);
			FibCode openCode = fibInfo.getFibCode_v2(openCodeValue);
			
			double openPriceValue = 0;
			
			for(int index = list_15m.size() - 1; index > 0; index--) {
				Klines current = list_15m.get(index);
				
				double hitPrice = isLong() ? current.getHighPriceDoubleValue() : current.getLowPriceDoubleValue();
				if(openPriceValue == 0 || 
						((isLong() && hitPrice < openPriceValue) || (isShort() && hitPrice > openPriceValue))) {
					openPriceValue = hitPrice;
				}
				
				if(current.lte(fibAfterKline)) {
					break;
				}
			}
			
			if(openPriceValue > 0) {

				this.childFibInfo = new FibInfo(fib0Value, openCodeValue, fibInfo.getDecimalPoint());
				
				double takeProfitCodeValue = this.childFibInfo.getFibValue(FibCode.FIB618);
				
				FibInfo stopLossFibInfo = new FibInfo(openCodeValue, takeProfitCodeValue, fibInfo.getDecimalPoint());
				double stopLossLimit = stopLossFibInfo.getFibValue(FibCode.FIB1_272);
				
				addPrices(new OpenPriceDetails(openCode, openPriceValue, stopLossLimit, takeProfitCodeValue, AutoTradeType.PRICE_ACTION, fibInfo));
				
			}

		}
		
		this.fibAfterKlines = new ArrayList<Klines>();
		
	}
	
	private void addPrices(OpenPrice price) {
		if(!PriceUtil.contains(openPrices, price) && price.getCode().gte(FibCode.FIB236)) {
			price.setResetStopLoss(resetStopLoss);
			price.setAutoTrade(autoTrade);
			price.setAutoClosePosition(autoClosePosition);
			price.setChildFibInfo(childFibInfo);
			price.setDualSidePositionStatus(dualSidePositionStatus);
			price.setTradeStyle(tradeStyle);
			openPrices.add(price);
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
	public List<OpenPrice> getOpenPrices() {
		return openPrices;
	}

	@Override
	public boolean isLong() {
		boolean result = false;
		if(fibInfo != null && fibInfo.getQuotationMode() == QuotationMode.LONG) {
			result = true;
		}
		return result;
	}
	
	@Override
	public boolean isShort() {
		boolean result = false;
		if(fibInfo != null && fibInfo.getQuotationMode() == QuotationMode.SHORT) {
			result = true;
		}
		return result;
	}
	
}