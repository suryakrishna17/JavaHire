package com.javahire.ui;

import com.javahire.ui.Html.Node;
import com.javahire.ui.LayoutView.PageContext;

import static com.javahire.ui.Html.*;
import static com.javahire.ui.LayoutView.*;

public final class ErrorView {

    private ErrorView() {}

    public static String render(PageContext ctx, int statusCode, String title, String message) {
        Node body = main(
                div(attrs().style("max-width:560px; margin:72px auto; padding:0 20px; text-align:center;"),
                        div(attrs().cls("card").style("padding:40px 28px;"),
                                div(attrs().cls("mono").style("font-size:2.8rem; font-weight:800; color:var(--primary);"), text(statusCode)),
                                h1(attrs().style("font-size:1.6rem; margin-top:8px;"), title),
                                p(message),
                                div(attrs().cls("actions-row").style("justify-content:center; margin-top:20px;"),
                                        a(attrs().cls("btn btn-primary").href("/"), "Back to Home"),
                                        a(attrs().cls("btn btn-outline").href("/jobs"), "Browse Jobs"))
                        )
                )
        );
        return page(ctx, body);
    }
}
