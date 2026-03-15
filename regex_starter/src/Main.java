import java.util.*;

public class Main{

	/* A quicker way to print things out */
	public static void p(String toPrint){
		System.out.println(toPrint);
	}

	public static void main(String[] args){

		/* Reads in the input and calls appropriate methods. */
		/* You DO NOT need to change anything here, but should read it over. */

		p("Enter Regular Expression:");

		Scanner in = new Scanner(System.in);
		String regEx = in.next();

		p("The expression you entered is: " + regEx);

		/* Build the NFA from the regular expression */
		NFA nfa = buildNFA(regEx);

		/* You can uncomment this line if you want to see the */
		/* machine your buildNFA method produced */
		//p("Machine: " + nfa);

		int n = in.nextInt();

		for(int i=0; i<n; i++){
			String input = in.next();
			if(nfa.acceptsString(input)) p("YES");
			else p("NO");
		}
	}


	/*
	 * buildNFA: Given a regular expression as a string, build the NFA object that
	 * represents a machine that would accept that regular expression.
	 * Psuedo-code is provided for your convenience
	 */
	public static NFA buildNFA(String exp){
		if (exp.isEmpty()) {
			NFA nfa = new NFA();
			nfa.addFinalState(nfa.getStartState());
			return nfa;
		}

		int depth = 0;
		int uIndex = -1;
		for (int i = 0; i < exp.length(); i++) {
			char c = exp.charAt(i);
			if (c == '(') depth++;
			else if (c == ')') depth--;
			else if (c == 'U' && depth == 0) { uIndex = i; break; }
		}

		if (uIndex != -1) {
			NFA result = null;
			int start = 0;
			depth = 0;
			for (int i = 0; i <= exp.length(); i++) {
				boolean atEnd = (i == exp.length());
				char c = atEnd ? 0 : exp.charAt(i);
				if (!atEnd && c == '(') depth++;
				else if (!atEnd && c == ')') depth--;
				else if ((atEnd || c == 'U') && depth == 0) {
					NFA segment = buildNFA(exp.substring(start, i));
					if (result == null) result = segment;
					else result.union(segment);
					start = i + 1;
				}
			}
			return result;
		}

		/* Case 3 - First character of exp is 'a' or 'd' */
		char first = exp.charAt(0);
		if (first == 'a' || first == 'd') {
			/* Build a simple single-transition NFA: start --(a/d)--> final */
			NFA nfa = new NFA();
			int finalState = nfa.addState();
			nfa.addFinalState(finalState);
			nfa.addTransition(nfa.getStartState(), first, finalState);

			if (exp.length() > 1 && exp.charAt(1) == '*') {
				/* Apply star, then concatenate with the rest after the '*' */
				nfa.star();
				nfa.concatenate(buildNFA(exp.substring(2)));
			} else {
				/* Just concatenate with the rest of the expression */
				nfa.concatenate(buildNFA(exp.substring(1)));
			}
			return nfa;
		}

		/* Case 4 - First character is an open paren */
		if (first == '(') {
			/* Find the matching closing paren */
			int closeIndex = -1;
			depth = 0;
			for (int i = 0; i < exp.length(); i++) {
				if (exp.charAt(i) == '(') depth++;
				else if (exp.charAt(i) == ')') {
					depth--;
					if (depth == 0) { closeIndex = i; break; }
				}
			}
			/* Build NFA for contents inside parens */
			NFA nfa = buildNFA(exp.substring(1, closeIndex));

			/* Optional challenge: * may or may not follow the closing paren */
			if (closeIndex + 1 < exp.length() && exp.charAt(closeIndex + 1) == '*') {
				nfa.star();
				nfa.concatenate(buildNFA(exp.substring(closeIndex + 2)));
			} else {
				nfa.concatenate(buildNFA(exp.substring(closeIndex + 1)));
			}
			return nfa;
		}

		/* Should never happen */
		return null;
	}

}