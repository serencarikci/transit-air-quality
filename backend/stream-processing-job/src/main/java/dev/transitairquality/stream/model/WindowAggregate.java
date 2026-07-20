package dev.transitairquality.stream.model;

import java.util.Objects;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

public class WindowAggregate implements Serializable {
	private static final long serialVersionUID = 1L;
	private final String vehicleId;
	private final String metric;
	private final Instant windowStart;
	private final Instant windowEnd;
	private final BigDecimal min;
	private final BigDecimal max;
	private final BigDecimal avg;
	private final BigDecimal stddev;
	private final long count;

	public WindowAggregate(String vehicleId, String metric, Instant windowStart, Instant windowEnd, BigDecimal min,
			BigDecimal max, BigDecimal avg, BigDecimal stddev, long count) {
		this.vehicleId = vehicleId;
		this.metric = metric;
		this.windowStart = windowStart;
		this.windowEnd = windowEnd;
		this.min = min;
		this.max = max;
		this.avg = avg;
		this.stddev = stddev;
		this.count = count;
	}

	public String vehicleId() {
		return vehicleId;
	}

	public String getVehicleId() {
		return vehicleId;
	}

	public String metric() {
		return metric;
	}

	public String getMetric() {
		return metric;
	}

	public Instant windowStart() {
		return windowStart;
	}

	public Instant getWindowStart() {
		return windowStart;
	}

	public Instant windowEnd() {
		return windowEnd;
	}

	public Instant getWindowEnd() {
		return windowEnd;
	}

	public BigDecimal min() {
		return min;
	}

	public BigDecimal getMin() {
		return min;
	}

	public BigDecimal max() {
		return max;
	}

	public BigDecimal getMax() {
		return max;
	}

	public BigDecimal avg() {
		return avg;
	}

	public BigDecimal getAvg() {
		return avg;
	}

	public BigDecimal stddev() {
		return stddev;
	}

	public BigDecimal getStddev() {
		return stddev;
	}

	public long count() {
		return count;
	}

	public long getCount() {
		return count;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		WindowAggregate other = (WindowAggregate) o;
		return Objects.equals(this.vehicleId, other.vehicleId) && Objects.equals(this.metric, other.metric)
				&& Objects.equals(this.windowStart, other.windowStart)
				&& Objects.equals(this.windowEnd, other.windowEnd) && Objects.equals(this.min, other.min)
				&& Objects.equals(this.max, other.max) && Objects.equals(this.avg, other.avg)
				&& Objects.equals(this.stddev, other.stddev) && this.count == other.count;
	}

	@Override
	public int hashCode() {
		return Objects.hash(vehicleId, metric, windowStart, windowEnd, min, max, avg, stddev, count);
	}

	@Override
	public String toString() {
		return "WindowAggregate[" + "vehicleId=" + vehicleId + ", " + "metric=" + metric + ", " + "windowStart="
				+ windowStart + ", " + "windowEnd=" + windowEnd + ", " + "min=" + min + ", " + "max=" + max + ", "
				+ "avg=" + avg + ", " + "stddev=" + stddev + ", " + "count=" + count + "]";
	}
}
