package coach.zander.chronicler.links;

import be.devijver.wikipedia.Parser;
import be.devijver.wikipedia.SmartLinkResolver;
import be.devijver.wikipedia.Visitor;
import coach.zander.chronicler.util.UrlResolver;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.apache.velocity.app.event.ReferenceInsertionEventHandler;
import org.apache.velocity.context.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public final class ChroniclerReferenceInsertionEventHandler
    implements ReferenceInsertionEventHandler {
  /** Context key for the name of the page being rendered; that name is not linked on it. */
  public static final String PAGE_SUBJECT = "pageSubject";

  private static final String TAG_DESCRIPTION = "description";
  private final InternalReferenceTagger tagger;
  private final SmartLinkResolver smartLinkResolver;

  @Autowired
  public ChroniclerReferenceInsertionEventHandler(
      InternalLinksProvider provider, UrlResolver resolver) {
    Objects.requireNonNull(provider, "provider must not be null");
    Objects.requireNonNull(resolver, "resolver must not be null");
    List<InternalLink> internalLinks = provider.getInternalLinks();
    List<String> names = new ArrayList<>();
    if (internalLinks != null) {
      for (InternalLink internalLink : internalLinks) {
        names.add(internalLink.getName());
      }
    }
    this.tagger = new InternalReferenceTagger(names);
    this.smartLinkResolver = new ChroniclerSmartLinkResolver(internalLinks, resolver);
  }

  private String parse(String contentString) {
    StringWriter writer = new StringWriter();
    Visitor visitor = new ChroniclerHtmlVisitor(writer, smartLinkResolver);
    Parser.withVisitor(contentString, visitor);
    writer.flush();
    return writer.toString();
  }

  @Override
  public Object referenceInsert(Context context, String reference, Object content) {
    String markup = "";
    if (content != null) {
      String contentString = content.toString();
      if (reference != null && reference.contains(TAG_DESCRIPTION)) {
        Object pageSubject = context == null ? null : context.get(PAGE_SUBJECT);
        contentString =
            tagger.tag(contentString, pageSubject == null ? null : pageSubject.toString());
      }
      markup = parse(contentString);
      if (!contentString.isEmpty() && reference != null && !reference.contains(TAG_DESCRIPTION)) {
        markup = markup.substring(markup.indexOf('>') + 1, markup.lastIndexOf('<'));
      }
    }
    return markup;
  }
}
