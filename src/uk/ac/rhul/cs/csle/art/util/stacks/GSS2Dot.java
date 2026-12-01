package uk.ac.rhul.cs.csle.art.util.stacks;

import java.io.PrintStream;

import uk.ac.rhul.cs.csle.art.term.TermTraverserText;

public class GSS2Dot {
  public GSS2Dot(GSSGLL gss, PrintStream outputStream, TermTraverserText outputTraverser, boolean indexed, boolean full, boolean indent, int depthLimit) {
    if (gss == null) return;
    PrintStream gssOut;
    gssOut = outputStream;
    gssOut.println("digraph \"GSS\" {\n" + "node[fontname=Helvetica fontsize=9 shape=box height = 0 width = 0 margin= 0.04  color=gray]\n"
        + "graph[ordering=out ranksep=0.1]\n" + "edge[arrowsize = 0.3  color=gray]");

    if (gss != null) for (GSSNode s : gss.nodes.keySet()) {
      gssOut.println("\"" + s + "\" [label=\"" + s.cfgNode.toStringAsProduction() + "\n" + s.inputIndex + "\"]");
      for (GSSEdge c : s.edges) // iterate over children
        gssOut.println("\"" + s + "\"->\"" + c.dst + "\"");
    }
    gssOut.println("}");
    gssOut.close();
  }
}
