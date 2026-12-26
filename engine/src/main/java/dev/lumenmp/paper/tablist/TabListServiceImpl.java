package dev.lumenmp.paper.tablist;

public final class TabListServiceImpl implements TabListService {

    private TabListFooterAdapter footerAdapter;
    private TabListHeaderAdapter headerAdapter;

    @Override
    public TabListFooterAdapter footerAdapter() {
        return this.footerAdapter;
    }

    @Override
    public void installFooter(final TabListFooterAdapter adapter) {
        this.footerAdapter = adapter;
    }

    @Override
    public TabListHeaderAdapter headerAdapter() {
        return this.headerAdapter;
    }

    @Override
    public void installHeader(final TabListHeaderAdapter adapter) {
        this.headerAdapter = adapter;
    }

    @Override
    public void install(final TabListFooterAdapter footerAdapter, final TabListHeaderAdapter headerAdapter) {
        this.installFooter(footerAdapter);
        this.installHeader(headerAdapter);
    }

    @Override
    public void install(final TabListAdapter adapter) {
        this.install(adapter, adapter);
    }
}
