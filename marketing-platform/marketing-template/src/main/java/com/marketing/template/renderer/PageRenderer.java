package com.marketing.template.renderer;

import com.marketing.template.model.TemplateConfig;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PageRenderer {

    public String render(TemplateConfig config) {
        String html = config.getHtmlTemplate();
        Map<String, Object> data = config.getDefaultConfig();

        // 简单的模板替换
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            html = html.replace(placeholder, String.valueOf(entry.getValue()));
        }

        return html;
    }

    public String renderWithStyle(TemplateConfig config) {
        String html = render(config);
        String css = config.getCssTemplate();
        String js = config.getJsTemplate();

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>%s</style>
            </head>
            <body>
                %s
                <script>%s</script>
            </body>
            </html>
            """.formatted(css != null ? css : "", html, js != null ? js : "");
    }
}
