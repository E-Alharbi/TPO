package Optimizer.Parameter.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Vector;

import Optimizer.Util.DecimalRangeIndexer;

public class ItemGroup {

	@Override
	public String toString() {
		return "ItemGroup [values=" + values + "]";
	}
	DecimalRangeIndexer DRI=null;
	Vector<String> values = new Vector<>();
	boolean Comma=false;
	public boolean isComma() {
		return Comma;
	}


	public void setComma(boolean comma) {
		Comma = comma;
	}


	public ItemGroup(String Min, String Max, String Step) {
		DRI = new DecimalRangeIndexer(
                new BigDecimal(Min),
                new BigDecimal(Max),
                new BigDecimal(Step)
        );
		
	}
	
	
	public ItemGroup(Vector<String> val) {
		super();
		values = val;
	}
public void AddComma() {
	for (int i = 0; i < values.size(); i++) {
		values.set(i, values.get(i) + ",");
    }
}
	public ItemGroup() {
	}

	public void add(String val) {
		values.add(val);
	}

	public int size() {
		if(DRI==null)
		return values.size();
		else
			return  DRI.count();
		
	}

	public String GetByIndexStr(int i) {
		if(DRI==null)
		return values.get(i);
		else {
			if(Comma)
			return DRI.valueAt(i)+",";
			else
			return String.valueOf( DRI.valueAt(i));
		}
	}
	public double GetByIndex(int i) {
		
	
			return DRI.valueAt(i);
		
	}
	
	public Double [] GetByIndices(long[] indices) {
		
		
			return DRI.values(indices);
			
		
	}

}
