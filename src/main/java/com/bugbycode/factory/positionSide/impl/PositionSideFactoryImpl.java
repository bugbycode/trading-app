package com.bugbycode.factory.positionSide.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.bugbycode.factory.positionSide.PositionSideFactory;
import com.bugbycode.module.Klines;
import com.bugbycode.module.SortType;
import com.bugbycode.module.trading.PositionSide;
import com.util.KlinesComparator;

public class PositionSideFactoryImpl implements PositionSideFactory {

	private List<Klines> list;
	
	private PositionSide ps = PositionSide.DEFAULT;
	
	public PositionSideFactoryImpl(List<Klines> list) {
		this.init(list);
	}
	
	private void init(List<Klines> list_) {
		this.list = new ArrayList<Klines>();
		
		if(!CollectionUtils.isEmpty(list_)) {
			this.list.addAll(list_);
		}
		
		if(list.size() < 298) {
			return;
		}
		
		KlinesComparator kc = new KlinesComparator(SortType.ASC);
		this.list.sort(kc);
		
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
		
		if(l_k.lt(h_k)) {//多头行情
			this.ps = PositionSide.LONG;
		} else if(h_k.lt(l_k)) {//空头行情
			this.ps = PositionSide.SHORT;
		}
	}
	
	public PositionSide getPositionSide() {
		return this.ps;
	}
}
