package dev.lumenmp.paper.tablist;

public interface TabListService {

    TabListFooterAdapter footerAdapter();

    void installFooter(final TabListFooterAdapter adapter);

    TabListHeaderAdapter headerAdapter();

    void installHeader(final TabListHeaderAdapter adapter);

    void install(final TabListFooterAdapter footerAdapter, final TabListHeaderAdapter headerAdapter);

    void install(final TabListAdapter adapter);
}
