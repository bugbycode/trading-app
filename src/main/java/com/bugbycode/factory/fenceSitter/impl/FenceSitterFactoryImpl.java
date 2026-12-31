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
import com.bugbycode.module.MarketSentiment;
import com.bugbycode.module.QuotationMode;
import com.bugbycode.module.SortType;
import com.bugbycode.module.TradeStyle;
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
	
	private Klines start = null;
	
	private Klines end = null;
	
	private OpenPrice openPrice;
	
	private AutoTrade autoTrade = AutoTrade.OPEN;
	
	private AutoClosePosition autoClosePosition = AutoClosePosition.OPEN;
	
	private DualSidePositionStatus dualSidePositionStatus = DualSidePositionStatus.CLOSE;
	
	private boolean resetStopLoss = false;
	
	private TradeStyle tradeStyle = TradeStyle.CONSERVATIVE;
	
	private PositionSide ps_mode = PositionSide.DEFAULT;
	
	public FenceSitterFactoryImpl(List<Klines> list, List<Klines> list_15m, PositionSide ps_mode) {
		if(ps_mode != null) {
			this.ps_mode = ps_mode;
		}
		this.init(list, list_15m);
	}
	
	private void init(List<Klines> list_, List<Klines> list_15m_) {
		
		this.list = new ArrayList<Klines>();
		this.list_15m = new ArrayList<Klines>();
		this.fibAfterKlines = new ArrayList<Klines>();
		
		if(!CollectionUtils.isEmpty(list_15m_)) {
			this.list_15m.addAll(list_15m_);
		}
		if(!CollectionUtils.isEmpty(list_)) {
			this.list.addAll(list_);
		}
		
		if(list.size() < 99 || CollectionUtils.isEmpty(list_15m)) {
			return;
		}
		
		KlinesComparator kc = new KlinesComparator(SortType.ASC);
		this.list.sort(kc);
		this.list_15m.sort(kc);
		
		PriceUtil.calculateMACD(list);
		PriceUtil.calculateAllBBPercentB(list);
		
		this.fibAfterKlines = new ArrayList<Klines>();
		
		PositionSide ps = getPositionSide();
		
		if(ps == PositionSide.DEFAULT) {
			return;
		}
		
		Klines third = null;
		Klines second = null;
		Klines first = null;
		
		for(int index = list.size() - 1; index > 0; index--) {
			Klines current = list.get(index);
			if(ps == PositionSide.SHORT) {//low - high - low
				if(third == null) {
					if(verifyLow_start(current)) {
						third = current;
					}
				} else if(second == null) {
					if(verifyHigh(current)) {
						second = current;
					}
				} else if(first == null) {
					if(verifyLow_end(current)) {
						first = current;
						break;
					}
				}
			} else if(ps == PositionSide.LONG) { // high - low - high
				if(third == null) {
					if(verifyHigh_start(current)) {
						third = current;
					}
				} else if(second == null) {
					if(verifyLow(current)) {
						second = current;
					}
				} else if(first == null) {
					if(verifyHigh_end(current)) {
						first = current;
						break;
					}
				}
			}
		}
		
		if(first == null || second == null || third == null) {
			return;
		}
		
		List<Klines> firstSubList = PriceUtil.subList(first, second, list);
		
		List<Klines> secondSubList = null;
		
		Klines startAfterFlag = null;
		if(ps == PositionSide.SHORT) {
			start = PriceUtil.getMaxPriceKLine(firstSubList);
			startAfterFlag = PriceUtil.getAfterKlines(start, firstSubList);
			if(startAfterFlag == null) {
				startAfterFlag = start;
			}
			secondSubList = PriceUtil.subList(startAfterFlag, third, list);
			end = PriceUtil.getMinPriceKLine(secondSubList);
			this.fibInfo = new FibInfo(start.getHighPriceDoubleValue(), end.getLowPriceDoubleValue(), start.getDecimalNum());
		} else if(ps == PositionSide.LONG) {
			start = PriceUtil.getMinPriceKLine(firstSubList);
			startAfterFlag = PriceUtil.getAfterKlines(start, firstSubList);
			if(startAfterFlag == null) {
				startAfterFlag = start;
			}
			secondSubList = PriceUtil.subList(startAfterFlag, third, list);
			end = PriceUtil.getMaxPriceKLine(secondSubList);
			this.fibInfo = new FibInfo(start.getLowPriceDoubleValue(), end.getHighPriceDoubleValue(), start.getDecimalNum());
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
			
			FibCode openCode = fibInfo.getFibCode_v2(openCodeValue);
			
			double openPriceValue = 0;

			for(int index = list.size() - 1; index > 0; index--) {
				
				Klines current = list.get(index);
				
				if(current.lte(end)) {
					break;
				}
				
				double hitPrice = mode == QuotationMode.LONG ? current.getHighPriceDoubleValue() : current.getLowPriceDoubleValue();
				if(openPriceValue == 0 || 
						((mode == QuotationMode.LONG && hitPrice < openPriceValue) || (mode == QuotationMode.SHORT && hitPrice > openPriceValue))) {
					openPriceValue = hitPrice;
				}
			}
			
			if(openPriceValue > 0) {

				Klines last_15m = PriceUtil.getLastKlines(list_15m);
				double stopLossLen = last_15m.getHighPriceDoubleValue() - last_15m.getLowPriceDoubleValue();
				double stopLossLimit = ps_mode == PositionSide.LONG ? openPriceValue - stopLossLen : openPriceValue + stopLossLen;
				stopLossLimit = PriceUtil.formatDoubleDecimalValue(stopLossLimit, last_15m.getDecimalNum());
				
				addPrices(new OpenPriceDetails(openCode, openPriceValue, stopLossLimit, AutoTradeType.FENCE_SITTER));
				
			}

		}
		
		this.fibAfterKlines = new ArrayList<Klines>();
		
	}
	
	private PositionSide getPositionSide() {
		PositionSide ps = PositionSide.DEFAULT;
		
		Klines last = PriceUtil.getLastKlines(list);
		
		if(verifyLong(last)) {
			ps = PositionSide.LONG;
		} else if(verifyShort(last)) {
			ps = PositionSide.SHORT;
		}
		
		return ps;
	}
	
	private boolean verifyLong(Klines current) {
		return current.getMacd() < 0;
	}
	
	private boolean verifyShort(Klines current) {
		return current.getMacd() > 0;
	}
	
	private boolean verifyHigh_start(Klines k) {
		return k.getDea() > 0;
	}
	
	private boolean verifyLow_start(Klines k) {
		return k.getDea() < 0;
	}
	
	private boolean verifyHigh(Klines k) {
		return k.getMacd() > 0 && k.getDea() > 0;
	}
	
	private boolean verifyLow(Klines k) {
		return k.getMacd() < 0 && k.getDea() < 0;
	}
	
	private boolean verifyHigh_end(Klines k) {
		return k.getMacd() > 0;
	}
	
	private boolean verifyLow_end(Klines k) {
		return k.getMacd() < 0;
	}
	
	private void addPrices(OpenPrice price) {
		if(price.getCode().gte(FibCode.FIB236)) {
			price.setResetStopLoss(resetStopLoss);
			price.setAutoTrade(autoTrade);
			price.setAutoClosePosition(autoClosePosition);
			price.setChildFibInfo(childFibInfo);
			price.setDualSidePositionStatus(dualSidePositionStatus);
			price.setTradeStyle(tradeStyle);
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
