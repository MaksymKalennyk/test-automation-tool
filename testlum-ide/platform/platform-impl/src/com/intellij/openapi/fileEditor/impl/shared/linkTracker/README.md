## LinkTracker

This is the service that saves the links between XML nodes of declaration (alias, locatorID)
and their last known values.

It allows renaming usages event when identifier has been cleared completely from UI.

Main problem: after identifier has been cleared, Cross-Reference service can't find the 
usages anymore as FileBasedIndex doesn't contain declaration of this identifier, so
 the rename operation is not possible to be performed.

To resolve this problem, LinkTracker stores the link "node -> lastKnownIdentifier" in 
the memory until user enters new identifier. In this case, we store the link after 
DOM reparse (that triggers with selectNorify, document reparse listener, etc), manual
changes in XML file (insertion/deletion/changing XML tags), any UI changes.

This service cannot help with saving the links after the node has been completely cuted
and paste somewhere (so obvious reasons) and after IDE restarts (as we don't store those
links in persistent memory).

Internally, LinkTracker users 2 main components:
* `SmartPsiElementPointer<XmlTag>`, that tracks PSI-elements via document changes.
* `Positional path` from root to the node that is used when SmartPointer gets invalidated.

SmartPointer and positional path are stored as `LinkedTag` object - method `createLink`.

So, after identifier gets cleared, new LinkedTag is put into `runtimeLinks`.
When user enters new identifier, method `findLinkFor` is called. If link is found,
we return `lastKnownAlias`.

If user deletes the node, `captureDeletionPath` saves the position, and after
deletion, `onNodeDeleted` shifts the positions to minus one (those that need to be shifted).

Method `reconcileAfterReparse` updates SmartPointer after writeDocument are
called (so a new document has been written).