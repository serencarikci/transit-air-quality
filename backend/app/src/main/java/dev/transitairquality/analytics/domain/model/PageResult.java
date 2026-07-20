package dev.transitairquality.analytics.domain.model;

import java.util.Objects;

import java.util.List;

public class PageResult<T> {
	private final List<T> content;
	private final int page;
	private final int size;
	private final long totalElements;

	public PageResult(List<T> content, int page, int size, long totalElements) {
		this.content = content;
		this.page = page;
		this.size = size;
		this.totalElements = totalElements;
	}

	public List<T> content() {
		return content;
	}

	public List<T> getContent() {
		return content;
	}

	public int page() {
		return page;
	}

	public int getPage() {
		return page;
	}

	public int size() {
		return size;
	}

	public int getSize() {
		return size;
	}

	public long totalElements() {
		return totalElements;
	}

	public long getTotalElements() {
		return totalElements;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PageResult<T> other = (PageResult<T>) o;
		return Objects.equals(this.content, other.content) && this.page == other.page && this.size == other.size
				&& this.totalElements == other.totalElements;
	}

	@Override
	public int hashCode() {
		return Objects.hash(content, page, size, totalElements);
	}

	@Override
	public String toString() {
		return "PageResult[" + "content=" + content + ", " + "page=" + page + ", " + "size=" + size + ", "
				+ "totalElements=" + totalElements + "]";
	}

	public int totalPages() {
		if (size <= 0) {
			return 0;
		}
		return (int) Math.ceil((double) totalElements / size);
	}

	public static <T> PageResult<T> of(List<T> content, int page, int size, long totalElements) {
		return new PageResult<>(content, page, size, totalElements);
	}
}
