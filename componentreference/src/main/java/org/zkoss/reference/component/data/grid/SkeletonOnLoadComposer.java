package org.zkoss.reference.component.data.grid;

import org.zkoss.reference.component.data.EmployeeService;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zul.Grid;
import org.zkoss.zul.ListModelList;

/**
 * Loads a large result when the page opens without holding up the page itself.
 * The page is sent with an empty grid in skeleton mode; the query runs in a
 * second request that the client sends back once it has rendered the page.
 */
public class SkeletonOnLoadComposer extends SelectorComposer<Component> {
    @Wire
    private Grid grid;
    private final EmployeeService service = new EmployeeService();

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        // Do not query here: the page would not reach the browser until the query returns.
        Events.echoEvent("onLoadData", grid, null);
    }

    @Listen("onLoadData = #grid")
    public void loadData() {
        grid.setModel(new ListModelList<>(service.findAll()));
        grid.setSkeleton(null);
    }
}
