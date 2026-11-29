import java.util.ArrayList;
import java.util.List;

/**
 * One page cut out of a longer list. Used by every "show list" screen.
 *
 * @param <T> type of the items in the list
 */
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

    /**
     * Cuts one page out of a list. An out-of-range page number is moved to the nearest valid page,
     * and an empty list still counts as one (empty) page.
     *
     * @param all           the full list
     * @param requestedPage page number, starting at 1
     * @param pageSize      number of items per page
     * @param <T>           item type
     * @return the requested page
     */
    public static <T> PageResult<T> of(List<T> all, int requestedPage, int pageSize) {
        int total = all.size();
        int pages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
        int page = Math.min(Math.max(1, requestedPage), pages);
        int from = (page - 1) * pageSize;
        int to = Math.min(from + pageSize, total);
        return new PageResult<>(new ArrayList<>(all.subList(from, to)), page, pages, from);
    }

    /** @return the items on this page */
    public List<T> getItems() {
        return items;
    }

    /** @return the page number, starting at 1 */
    public int getPageNumber() {
        return pageNumber;
    }

    /** @return the total number of pages (at least 1) */
    public int getTotalPages() {
        return totalPages;
    }

    /** @return the position (0-based) of this page's first item in the full list */
    public int getStartIndex() {
        return startIndex;
    }
}
