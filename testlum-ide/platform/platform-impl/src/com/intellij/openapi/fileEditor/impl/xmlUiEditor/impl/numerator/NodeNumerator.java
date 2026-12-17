// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator;

import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration.CountChildrenAsScenarioStep;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration.IgnoreTagAsScenarioStep;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Include;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.openapi.grid.parser.CsvFileParser;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.UserDataHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Scanner;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Utility class the only purpose of which is to perform proper population of XML elements
 * of an XML tree with a correct step number during scenario execution performed by Testlum Core. Later
 * this information is used for a proper automatic management of expected files which relates to certain
 * tags when specific {@code XmlPreviewTree} events occur (node adding/removing/moving).
 * <p>
 * <p>
 * Testlum Core has a specific logic related to step numeration for several commands. Some of them are listed below:
 * <ul>
 * <li> {@code <auth>}: +1 for auth, +1 for each internal command, if isAutoLogout in {@code integration.xml},
 * then +1 for next command after auth tag closing </li>
 * <li> {@code <repeat>}: +1 for repeat and + 1 for every command inside it
 * AND all commands are executed N times (specified by {@code times} attribute)</li>
 * <li> {@code <assert>}: +1 for assert and +1 for every child tag of type equal/notEqual </li>
 * <li> {@code <kafka>}: +1 for kafka and +1 for every child tag of type send/receive </li>
 * <li> {@code <rabbitmq>}: +1 for rabbitmq and +1 for every child tag of type send/receive </li>
 * <li> {@code <sqs>}: +1 for sqs and +1 for every child tag of type send/receive </li>
 * <li> {@code <s3>}: +1 for s3 and +1 for every child tag of type file/bucket </li>
 * <li> {@code <websocket>}: +1 for websocket and +1 for every child tag of type send/receive or send/receive/subscribe inside stomp tag </li>
 * <li> {@code webAssert}: +1 for every child BUT doesn't increment for itself</li>
 * <li>assert, assertNative, hotKey, subcommand -> (mobile, native, web, mobileRepeat, nativeRepeat, webRepeat, webView, switchToFrame)</li>
 * </ul>
 * <p>
 * For other rules clarifications take a look at Testlum's Core {@code ScenarioRunner#idGenerator} and
 * {@code InterpreterDependencies#position} and {@code ExecutorDependencies#position} (see code occurrence).
 * <p>
 * As it follows, rules are specific, and it's quite hard to write a proper abstract algorithm. So to process them properly
 * via Testlum IDE, these rules should be kept as a metadata to provide hints for IDE. For this purpose annotations are used.
 * The reason why we need such annotations is that since Testlum Core is an open-source product any user can modify or create
 * their own commands which have specific rules for scenario step numeration. Their commands should be processed
 * by Testlum IDE properly, so if they configure commands in a correct way, Testlum IDE will have enough required
 * information to make auto-management of expected files possible.
 * <p>
 * Moreover, even some standard commands of Testlum Core can have specific varying rules, for example some step numeration
 * rules are dependent on configuration set in {@code integration.xml} as it is for
 * {@code com.knubisoft.testlum.testing.model.global_config.Auth#autoLogout}. If this value is true, then Testlum
 * Core automatically adds a new scenario step after performed commands inside {@code <auth>} tag, so the next
 * command's step number value is +2 bigger then the last command inside {@code <auth>} tag.
 *
 * @author Serhii Diakonov
 * @see IgnoreTagAsScenarioStep
 * @see CountChildrenAsScenarioStep
 */
public class NodeNumerator {

  public static final List<String> REPEATABLE_TAG_TYPES = List.of("repeat");

  public static final String METADATA_KEY = "scenario-step-number-metadata";

  private static final String IGNORE_NODE_KEY = "ignore-node-during-event";

  /**
   * Performs nodes numeration starting from {@code root} for all XML tree nodes recursively
   * and sets the node number into the node as a user object. Node number is required for
   * auto-managing of expected files' namings because it uses number of a node as a scenario step number
   * Rules for node number increment is based on specifics of Testlum Core,
   * so for such rules check {@code Testlum Core/ScenarioCollector#updateCommands}.
   *
   * @param root The very first XML element of an XML file to start numeration process with
   */
  public static void numerateNodes(Element root, XmlPreviewFileEditor editor) {
    numerateNodes(root, 0, editor);
  }

  /**
   * Retrieves node number metadata which contains information about
   * node number as a scenario step, if the node is a child for
   * {@code repeat} tag and its step number as a list in such case
   *
   * @param node element of an XML tree for scenario
   * @return {@code NodeNumberMetadata} instance which contains metadata related to
   * node's position
   */
  public static NodeNumberMetadata getNodeNumberMetadata(Node node) {
    return (NodeNumberMetadata)node.getUserData(METADATA_KEY);
  }

  public static NodeCountIgnored getNodeIgnoreData(Node node) {
    return (NodeCountIgnored)node.getUserData(IGNORE_NODE_KEY);
  }

  public static NodeNumberMetadata tryFindNodeNumberMetadataByHierarchy(Node node) {
    NodeNumberMetadata metadata = getNodeNumberMetadata(node);
    if (metadata != null || node.getParentNode() == null) {
      return metadata;
    }
    return tryFindNodeNumberMetadataByHierarchy(node.getParentNode());
  }

  public static int getBiggestNodeNumber(Node node) {
    NodeNumberMetadata metadata = getNodeNumberMetadata(node);
    if (metadata != null) {
      return metadata.biggestNodeStepNumber();
    }
    return 0;
  }

  public static List<Integer> getAllNodeStepNumbers(Node node) {
    NodeNumberMetadata metadata = getNodeNumberMetadata(node);
    if (metadata != null) {
      List<Integer> allStepNumbers = new ArrayList<>();
      allStepNumbers.add(metadata.stepNumber());
      allStepNumbers.addAll(metadata.alternativeStepNumbers());
      return allStepNumbers;
    }
    return Collections.emptyList();
  }

  /**
   * Recursively traverses an XML DOM node and assigns a sequential step number
   * to each element that qualifies as a "scenario step".
   * The step number is stored in the node’s user data using a {@link NodeNumberMetadata} object.
   *   <li>If the current node is <b>not</b> annotated with {@code @IgnoreTagAsScenarioStep},
   *       its step number is incremented and stored.</li>
   *   <li>Each child node is processed recursively:
   *     <ul>
   *       <li>If the child class is annotated with {@code @CountChildrenAsScenarioStep},
   *           the recursion dives into children (optionally skipping the parent depending on {@code excludeItself}).</li>
   *       <li>If {@code excludeItself = true}, the current node is marked as ignored by setting user data
   *           with the {@code IGNORE_NODE_KEY} key and a {@link NodeCountIgnored} object.</li>
   *       <li>If the child is a standard step, it is assigned a unique step number directly.</li>
   *     </ul>
   *   </li>
   *   <li>After processing, the largest step number encountered in this subtree is returned
   *       to ensure correct step propagation to the parent level.</li>
   * </ol>
   *
   * @param node              The current XML node to numerate.
   * @param currentStepNumber The step number at which to begin counting.
   * @return The highest step number found within this node and its subtree.
   */
  private static int numerateNodes(Node node, int currentStepNumber, XmlPreviewFileEditor editor) {
    Tag<?> nodeTag = TagHolder.tryFindTagByContext(node);
    //System.out.println("nodeTag: " + nodeTag.getName());
    Class<?> clazz = nodeTag.getClazz();
    int biggestStepNumber = currentStepNumber;
    int nodeStepNumber = currentStepNumber;

    if (!clazz.isAnnotationPresent(IgnoreTagAsScenarioStep.class)) {
      nodeStepNumber = ++currentStepNumber;
      biggestStepNumber = currentStepNumber;
    }
    //System.out.println("Processing children of size " + XMLUtil.getElementNodes(node).size());
    for (Node childNode : XMLUtil.getElementNodes(node)) {
      Tag<?> childNodeTag = TagHolder.tryFindTagByContext(childNode);
      //System.out.println("Found tag for child node " + childNodeTag);
      if (childNodeTag != null) {
        Class<?> childNodeTagClazz = childNodeTag.getClazz();
        if (childNodeTagClazz == Include.class) {
          int includeNodesCount = numerateStepForIncludeNode((Element)childNode, editor);
          int includeTagStepNumber = currentStepNumber + 1;
          currentStepNumber += includeNodesCount;
          biggestStepNumber = Math.max(biggestStepNumber, currentStepNumber);
          NodeNumeratorAlternativeStepUtil.setAlternativeStepForIncludeMetadata(currentStepNumber, childNode, includeTagStepNumber);
        }
        //System.out.println("Processing class " + childNodeTagClazz.getName());
        if (!childNodeTagClazz.isAnnotationPresent(IgnoreTagAsScenarioStep.class)) {
          if (childNodeTagClazz.isAnnotationPresent(CountChildrenAsScenarioStep.class)) {
            //System.out.println("Attempting to count children for tag of class " + childNodeTagClazz.getSimpleName());
            boolean excludeItself = childNodeTagClazz.getAnnotation(CountChildrenAsScenarioStep.class).excludeItself();
            if (excludeItself){
              childNode.setUserData(IGNORE_NODE_KEY, new NodeCountIgnored(), new ClonableUserDataHandler());
            }
            currentStepNumber = numerateNodes(childNode, excludeItself ? currentStepNumber - 1 : currentStepNumber, editor); // Update our current step counter from the recursive call
            biggestStepNumber = Math.max(biggestStepNumber, currentStepNumber); // Update the biggest step number
          }
          else {
            currentStepNumber++;
            //System.out.printf("Node: %s, step: %d", childNode.getNodeName(), currentStepNumber);
            biggestStepNumber = Math.max(biggestStepNumber, currentStepNumber);
            childNode.setUserData(METADATA_KEY, new NodeNumberMetadata(currentStepNumber, currentStepNumber, new ArrayList<>()),
                                  new ClonableUserDataHandler());
          }
          if (NodeNumeratorPostStepUtil.hasPostStepShift(childNodeTagClazz)) {
            //System.out.println("Attempting to shift numeration after processing tag of class " + childNodeTagClazz.getSimpleName());
            currentStepNumber += NodeNumeratorPostStepUtil.applyPostStepShift(childNodeTagClazz, childNode);
          }
        }
      }
    }

    int finalBiggestStepNumber = biggestStepNumber;

    if (REPEATABLE_TAG_TYPES.contains(node.getNodeName())) {
      RepeatNodeNumerationProcessor repeatNodeProcessor = new RepeatNodeNumerationProcessor();
      finalBiggestStepNumber = repeatNodeProcessor.getBiggestNumberOfRepeatableTag(node, biggestStepNumber, nodeStepNumber, finalBiggestStepNumber);
    }

    node.setUserData(METADATA_KEY, new NodeNumberMetadata(nodeStepNumber, finalBiggestStepNumber, new ArrayList<>()), new ClonableUserDataHandler());
    //System.out.println("For node " + node.getNodeName() + " step = " + nodeStepNumber + ", biggest node number = " + finalBiggestStepNumber);

    return finalBiggestStepNumber;
  }

  private static int numerateStepForIncludeNode(Element childNode, XmlPreviewFileEditor editor) {
    String includedPathFromAttr = childNode.getAttribute(TestlumAttributeNamesBundle.message("attribute.scenario"));
    if (StringUtils.isBlank(includedPathFromAttr)) {
      return 0;
    }
    String fullScenarioPath = FileUtils.getFullyQualifiedScenarioPath(includedPathFromAttr);
    ParsingService parsingService = new ParsingService(editor.getFile());
    Path includedScenarioPath = Path.of(fullScenarioPath);
    VirtualFile includedVirtualFile = LocalFileSystem.getInstance().findFileByNioFile(includedScenarioPath);
    if (includedVirtualFile == null || !"xml".equals(includedVirtualFile.getExtension())) {
      return 0;
    }
    watchIncludedFile(includedVirtualFile, editor);
    parsingService.parse(FileUtils.getDocumentFromPath(includedScenarioPath).getText());
    Document domDocument = parsingService.getDom();
    if (domDocument == null || domDocument.getDocumentElement() == null) {
      return 0;
    }
    if (!TestlumNodeNamesBundle.message("node.scenario").equals(domDocument.getDocumentElement().getNodeName())){
      return 0;
    }
    return numerateNodes(domDocument.getDocumentElement(), 0, editor);
  }

  private static void watchIncludedFile(final VirtualFile includedFile, final XmlPreviewFileEditor editor) {
    Set<VirtualFile> watchedIncludes = editor.getXmlTree().getWatchedIncludedFiles();
    if (watchedIncludes.contains(includedFile)) {
      return;
    }
    watchedIncludes.add(includedFile);
    com.intellij.openapi.editor.Document includedDoc = FileDocumentManager.getInstance().getDocument(includedFile);
    if (includedDoc == null) {
      return;
    }
    includedDoc.addDocumentListener(new DocumentListener() {
      @Override
      public void documentChanged(@NotNull DocumentEvent event) {
        Document document = editor.getDOMDocument();
        Element rootXmlNode = document.getDocumentElement();
        numerateNodes(rootXmlNode, editor);
      }
    }, editor);
  }

  private static void applyAlternativeNumbersRecursivelyBottomUp(Node node, int span, int times) {
    NodeNumberMetadata metadata = getNodeNumberMetadata(node);
    if (metadata != null) {
      List<Integer> newAlts = new ArrayList<>(metadata.alternativeStepNumbers());

      List<Integer> currentExecutions = new ArrayList<>();
      currentExecutions.add(metadata.stepNumber());
      currentExecutions.addAll(metadata.alternativeStepNumbers());

      for (int i = 1; i < times; i++) {
        int offset = i * span;
        for (int exec : currentExecutions) {
          newAlts.add(exec + offset);
        }
      }

      Collections.sort(newAlts);
      int biggest = newAlts.isEmpty() ? metadata.biggestNodeStepNumber() : newAlts.get(newAlts.size() - 1);

      node.setUserData(
        METADATA_KEY,
        new NodeNumberMetadata(metadata.stepNumber(), biggest, newAlts),
        new ClonableUserDataHandler()
      );
    }

    for (Node child : XMLUtil.getElementNodes(node)) {
      applyAlternativeNumbersRecursivelyBottomUp(child, span, times);
    }
  }

  public static Tag<?> findTagByName(Node childNode) {
    return ContainerUtil.find(TagHolder.getTags().values(), tag -> childNode.getNodeName().equals(tag.getXmlTagName()));
  }

  public record NodeNumberMetadata(int stepNumber,
                                   int biggestNodeStepNumber,
                                   List<Integer> alternativeStepNumbers) {
  }

  public record NodeCountIgnored(){}

  /**
   * Sets a user data to {@code src} node from {@code dst} node when
   * {@code Node#cloneNode} method is called. The handler is required because
   * mentioned method doesn't perform cloning user data and user data handler
   * from {@code dst} node to {@code src} node.
   *
   * @see Node#cloneNode(boolean)
   */
  public static class ClonableUserDataHandler implements UserDataHandler {
    @Override
    public void handle(short operation, String key, Object data, Node src, Node dst) {
      if (operation == NODE_CLONED) {
        dst.setUserData(METADATA_KEY, src.getUserData(METADATA_KEY), this);
        dst.setUserData(IGNORE_NODE_KEY, src.getUserData(IGNORE_NODE_KEY), this);
      }
    }
  }

  private static class RepeatNodeNumerationProcessor {

    private static final String TIME_ATTR_NAME = TestlumAttributeNamesBundle.message("attribute.times");
    private static final String VARIATIONS_ATTR_NAME = TestlumAttributeNamesBundle.message("attribute.variations");

    public int getBiggestNumberOfRepeatableTag(final Node node, int biggestStepNumber, int nodeStepNumber, int finalBiggestStepNumber) {
      //System.out.println("Calculating repeats for node: " + node.getNodeName());
      String repeatValue = XMLUtil.getNodeAttributeValue(node, TIME_ATTR_NAME);
      String variationsValue = XMLUtil.getNodeAttributeValue(node, VARIATIONS_ATTR_NAME);
      int repeatCyclesAmount = 1;
      if (!StringUtil.isEmptyOrSpaces(variationsValue) && variationsFileExists(variationsValue)) {
        repeatCyclesAmount = getNumberOfIterationsFromVariationsFile(variationsValue);
      } else if (repeatValue != null && repeatValue.matches("\\d+")) {
        repeatCyclesAmount = Integer.parseInt(repeatValue);
      }

      if (repeatCyclesAmount > 1) {
        int singleIterationSpan = biggestStepNumber - nodeStepNumber;
        finalBiggestStepNumber = biggestStepNumber + singleIterationSpan * (repeatCyclesAmount - 1);

        for (Node childNode : XMLUtil.getElementNodes(node)) {
          applyAlternativeNumbersRecursivelyBottomUp(childNode, singleIterationSpan, repeatCyclesAmount);
        }
      }
      return finalBiggestStepNumber;
    }

    private boolean variationsFileExists(final String variationsValue) {
      Optional<Path> variationsFile = getVariationsFile(variationsValue);
      return variationsFile.isPresent() && variationsFile.get().toFile().exists();
    }

    private Optional<Path> getVariationsFile(final String variationsValue) {
      Path dataDir = DataFilesCollector.getDataDir(ActiveProjectHolder.getActiveProject());
      return Optional.ofNullable(FileUtils.findFile(dataDir, variationsValue));
    }

    private int getNumberOfIterationsFromVariationsFile(final String variationsValue) {
      return getVariationsFile(variationsValue)
        .map(file -> {
          try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return (int) lines.skip(1)
              .filter(line -> !StringUtil.isEmptyOrSpaces(line))
              .count();
          } catch (IOException e) {
            System.err.println("Failed to read variations file: " + variationsValue);
            e.printStackTrace();
          }
          return 0;
        }).orElse(0);
    }
  }
}
