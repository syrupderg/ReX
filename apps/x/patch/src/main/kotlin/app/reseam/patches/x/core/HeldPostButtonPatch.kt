// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.core

import app.reseam.patch.Type
import app.reseam.patch.appEntry
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import dev.syrup.rex.x.postactions.bindings.HeldPostButton

/** Tells which button under a post someone holds, and what the post holds. */
val heldPostButtons = patch {
    compatibleWith(X)
    dependsOn(xPosts)

    execute {
        appEntry { HeldPostButton.start(application) }
        HeldPostButton.heldAction.implement {
            whenInstanceOf(param(0), heldEvent.descriptor) {
                returnValue(param(0).cast(heldEvent.descriptor).fieldOfType(postButton.descriptor).field(buttonAction))
            }
            returnNull()
        }
        HeldPostButton.presentedPost.implement {
            returnValue(param(0).cast(postButtonEvent.parameterTypes[0]).fieldOfType(contextualPost.descriptor))
        }
        HeldPostButton.postId.implement {
            returnValue(param(0).cast(contextualPost.descriptor).fieldOfType(canonicalPost.descriptor).field(canonicalId).field(idValue))
        }
        HeldPostButton.postText.implement {
            returnValue(param(0).cast(contextualPost.descriptor).fieldOfType(canonicalPost.descriptor).field(canonicalText))
        }
        HeldPostButton.authorScreenName.implement {
            val author = param(0).cast(contextualPost.descriptor).fieldOfType(canonicalPost.descriptor).field(canonicalAuthor)
            whenInstanceOf(author, authorField.type) {
                returnValue(author.cast(authorField.type).callInterface(authorField.type, screenNameGetter.name, "()${Type.String}"))
            }
            returnNull()
        }
    }
}

private val contextualPost = klass("contextualPost") { strings("ContextualPost(canonicalPost=") }
private val canonicalPost = klass("canonicalPost") { strings("CanonicalPost(id=") }
private val canonicalToString = method("canonicalPostToString") {
    inClass(canonicalPost)
    name("toString")
}
private val canonicalId = fieldAfter(canonicalToString, "CanonicalPost(id=")
private val canonicalText = fieldAfter(canonicalToString, ", text=")
private val canonicalAuthor = fieldAfter(canonicalToString, ", author=")

private val heldEvent = klass("heldPostButtonEvent") { strings("DidLongClickInlineActionEntry(inlineActionEntry=") }
private val postButton = klass("postButton") { strings("InlineActionEntry(actionType=") }
private val buttonAction = fieldAfter(
    method("postButtonToString") {
        inClass(postButton)
        name("toString")
    },
    "InlineActionEntry(actionType=",
)

/** Handles every tap and hold on the buttons under a post: the presenter comes first, the event last. */
val postButtonEvent = method("postButtonEvent") {
    returns(Type.Void)
    strings("tweet", "opened")
    calls { owner(heldEvent.descriptor) }
}
