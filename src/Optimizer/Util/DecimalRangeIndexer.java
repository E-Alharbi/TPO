package Optimizer.Util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Vector;

public final class DecimalRangeIndexer {
	
	 private final BigDecimal start;
	    private final BigDecimal step;
	    private final int scale;
	    private final int count;   

	    public DecimalRangeIndexer(BigDecimal start, BigDecimal end, BigDecimal step) {
	        if (step.signum() <= 0) throw new IllegalArgumentException("step must be > 0");
	        if (start.compareTo(end) > 0) throw new IllegalArgumentException("start <= end required");

	        this.start = start;
	        this.step = step;
	        this.scale = Math.max(0, step.stripTrailingZeros().scale());

	        // count = floor((end - start)/step) + 1
	        BigDecimal diff = end.subtract(start);
	        BigDecimal q = diff.divide(step, 0, RoundingMode.FLOOR);

	        this.count = q.intValueExact() + 1; // throws if doesn't fit in long
	    }

	    public int count() {
	        return count;
	    }

	    public double valueAt(long index) {
	        if (index < 0 || index >= count) throw new IndexOutOfBoundsException();

	        BigDecimal v = start.add(step.multiply(BigDecimal.valueOf(index)));
	        return v.setScale(scale, RoundingMode.UNNECESSARY).doubleValue();
	    }
	    public Double[] values(long[] indices) {
	        if (indices == null) {
	            throw new IllegalArgumentException("indices must not be null");
	        }

	        Double[] values = new Double[indices.length];

	        for (int i = 0; i < indices.length; i++) {
	            long index = indices[i];

	            if (index < 0 || index >= count) {
	                throw new IndexOutOfBoundsException(
	                    "index out of range at position " + i + ": " + index
	                );
	            }

	            BigDecimal v = start.add(step.multiply(BigDecimal.valueOf(index)));
	            values[i] = v.setScale(scale, RoundingMode.UNNECESSARY).doubleValue();
	        }

	        return values;
	    }
	    public static void main(String[] args) {
	    	DecimalRangeIndexer r = new DecimalRangeIndexer(
	                new BigDecimal("-100"),
	                new BigDecimal("100"),
	                new BigDecimal("0.0000001")
	        );

	        System.out.println("count = " + r.count());
	        System.out.println("idx 0  = " + r.valueAt(0));
	        System.out.println("idx 1  = " + r.valueAt(10)); // -99.9999999999999999 (adding +1e-16)
	        System.out.println(Long.MAX_VALUE);
	    }
	    
}