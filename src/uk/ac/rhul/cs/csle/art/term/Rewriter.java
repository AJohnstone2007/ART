package uk.ac.rhul.cs.csle.art.term;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import uk.ac.rhul.cs.csle.art.util.Util;

public class Rewriter {
  private TRRules tr;
  private int rewriteAttemptCounter;
  private int rewriteStepCounter;
  private final Map<Integer, Set<Integer>> cycleCheck = new HashMap<>();
  private Map<Integer, Integer> variableMap;
  private final int printDepth = 2;

  private int rewriteAttempt(int term, int relationTerm, int level) { // return rewritten term and set rewriteAttemptOutcome

    if (relationTerm == 0) Util.fatal("ESOS rewrite attempted on null relation");

    variableMap = tr.reverseVariableNamesByRule.get(term);
    Util.trace(4, level,
        "Rewrite attempt " + ++rewriteAttemptCounter + ": " + ITerms.instance.toString(term, ITerms.instance.plainTextTraverser, false, printDepth, variableMap)
            + " " + ITerms.instance.toString(relationTerm, variableMap));
    if (!cycleCheck.containsKey(relationTerm)) cycleCheck.put(relationTerm, new HashSet<>());
    Set<Integer> cycleSet = cycleCheck.get(relationTerm);
    // if (cycleSet.contains(configuration)) throw new ARTExceptionFatal("cycle detected " +ScriptTermInterpreter.iTerms.toString(configuration)
    // +ScriptTermInterpreter.iTerms.toString(relationTerm));
    cycleSet.add(term);

    if (tr.isTerminatingConfiguration(term, relationTerm)) {
      Util.trace(4, level + 1, "Terminal " + ITerms.instance.toString(term));
      return term;
    }

    int rootTheta = tr.thetaFromConfiguration(term);
    Map<Integer, List<Integer>> rulesForThisRelation = tr.trRules.get(relationTerm);

    List<Integer> ruleList = null;

    if (rulesForThisRelation != null) { // There may be no rules at all in this relation!
      ruleList = rulesForThisRelation.get(ITerms.instance.termSymbolStringIndex(rootTheta));
      if (ruleList == null) ruleList = rulesForThisRelation.get(ITerms.instance.findString("")); // Default rules - 1 Oct 24 What are these?
    }

    if (ruleList == null) {
      Util.warning(
          "No rules in relation " + ITerms.instance.toString(relationTerm, variableMap) + " for constructor " + ITerms.instance.termSymbolString(rootTheta));
      return term;
    }

    nextRule: for (int ruleIndex : ruleList) {
      variableMap = tr.reverseVariableNamesByRule.get(ruleIndex);
      // Util.info("Variable map: ");
      // for (int i :rw.variableMap.keySet())
      // Util.info(i + ":" + ScriptTermInterpreter.iTerms.getString(variableMap.get(i)));
      Util.trace(5, level, ITerms.instance.toString(ruleIndex, ITerms.instance.plainTextTraverser, false, -1, variableMap)); // Announce
                                                                                                                             // the
                                                                                                                             // next
                                                                                                                             // rule
                                                                                                                             // we
                                                                                                                             // are
                                                                                                                             // going
                                                                                                                             // to
                                                                                                                             // try
      int lhs = ITerms.instance.subterm(ruleIndex, 1, 1, 0);
      int premises = ITerms.instance.subterm(ruleIndex, 1, 0);
      int premiseCount = ITerms.instance.termArity(premises);
      int rhs = ITerms.instance.subterm(ruleIndex, 1, 1, 2);
      int[] bindings = new int[ITerms.instance.variableCount];

      int ruleLabel = tr.thetaFromConfiguration(ruleIndex);
      if (!ITerms.instance.matchZeroSV(term, lhs, bindings)) {
        Util.trace(5, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + " Theta match failed: seek another rule");
        continue nextRule;
      }
      Util.trace(7, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "bindings after Theta match "
          + tr.bindingsToString(bindings, variableMap));

      // Now work through the premises
      for (int premiseNumber = 0; premiseNumber < premiseCount; premiseNumber++) {
        int premise = ITerms.instance.subterm(premises, premiseNumber);
        Util.trace(6, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "premise " + (premiseNumber + 1) + " "
            + ITerms.instance.toString(premise, variableMap));
        if (ITerms.instance.hasSymbol(premise, "trMatch")) {// |> match expressions
          if (!ITerms.instance.matchZeroSV(ITerms.instance.substitute(bindings, ITerms.instance.subterm(premise, 0), 0), ITerms.instance.subterm(premise, 1),
              bindings)) {
            Util.trace(6, level,
                ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "premise " + (premiseNumber + 1) + " failed: seek another rule");
            continue nextRule;
          }
        } else { // transition
          if (ITerms.instance.hasSymbol(premise, "trTransition")) {
            int rewriteTerm = ITerms.instance.substitute(bindings, tr.thetaLHSFromConfiguration(premise), 0);
            int rewriteRelation = ITerms.instance.subterm(premise, 1);
            int rewrittenTerm = rewriteAttempt(rewriteTerm, rewriteRelation, level + 1);
            if (rewrittenTerm < 0) {
              Util.trace(6, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "premise" + (premiseNumber + 1)
                  + " failed: seek another rule");
              continue nextRule;
            }
            if (!ITerms.instance.matchZeroSV(rewrittenTerm, ITerms.instance.subterm(premise, 2), bindings)) continue nextRule;
          } else
            Util.fatal("eSOS - unknown premise kind " + ITerms.instance.toString(premise, variableMap));
        }
        Util.trace(7, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "bindings after premise " + (premiseNumber + 1)
            + " " + tr.bindingsToString(bindings, variableMap));
      }

      term = ITerms.instance.substitute(bindings, rhs, 0);
      Util.trace(4, level, ITerms.instance.toString(ITerms.instance.subterm(ruleLabel, 0), variableMap) + "rewrites to "
          + ITerms.instance.toString(term, ITerms.instance.plainTextTraverser, false, printDepth, variableMap));

      return term;
    }
    // If we get here, then no rules succeeded
    return term;
  }

  private int stepper(int inputTerm) {
    rewriteAttemptCounter = rewriteStepCounter = 0;

    int oldTerm = inputTerm;
    int relation = tr.defaultStartRelation;
    int newTerm;

    while (true) {
      for (int i : cycleCheck.keySet())
        cycleCheck.get(i).clear();
      Util.trace(3, 0, "Step " + ++rewriteStepCounter + " " + ITerms.instance.toString(oldTerm, ITerms.instance.plainTextTraverser, false, printDepth, null));
      newTerm = rewriteAttempt(oldTerm, relation, 1);
      if (tr.isTerminatingConfiguration(newTerm, relation) || newTerm == oldTerm /* nothing changed */) break;
      oldTerm = newTerm;
    }

    Util.trace(2, 0,
        (tr.isTerminatingConfiguration(newTerm, relation) ? "Normal termination on " : "Stuck on ") + ITerms.instance.toString(newTerm, variableMap) + " after "
            + rewriteStepCounter + " step" + (rewriteStepCounter == 1 ? "" : "s") + " and " + rewriteAttemptCounter + " rewrite attempt"
            + (rewriteAttemptCounter == 1 ? "" : "s"));
    return newTerm;
  }

  public int rewrite(int currentDerivationTerm, TRRules rewriteRules) {
    if (currentDerivationTerm == 0) {
      Util.warning("no curent derivation term - skipping rewrites");
      return currentDerivationTerm;
    }

    if (rewriteRules.defaultStartRelation == 0) {
      Util.warning("no rewrite rules defined - skipping rewrites");
      return currentDerivationTerm;
    }
    tr = rewriteRules;
    tr.normalise();

    return stepper(currentDerivationTerm);
  }
}
