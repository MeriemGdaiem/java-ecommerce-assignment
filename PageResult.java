import java.util.ArrayList;
import java.util.List;

public final class PageResult<T> {

    private final List<T> items;
    private final int pageNumber;
    private final int totalPages;
    private final int startIndex;

    private PageResult(List<T> items, int pageNumber, int totalPages, int startIndex) {
        this.items = items;
        this.pageNumber = pageNumber;
        this.totalPages = totalPages;
        this.startIndex = startIndex;
    }
    public static <T> PageResult<T> of(List<T> all, int requestedPage, int pageSize) {
        int total = all.size();
        int pages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
        int page = Math.min(Math.max(1, requestedPage), pages);
        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        return new PageResult<>(new ArrayList<>(all.subList(from, to)), page, pages, from);
    }
    public List<T> getItems() {
        return items;
    }
    public int getPageNumber() {
        return pageNumber;
    }
    public int getTotalPages() {
        return totalPages;
    }
    public int getStartIndex() {
        return startIndex;
    }
}
