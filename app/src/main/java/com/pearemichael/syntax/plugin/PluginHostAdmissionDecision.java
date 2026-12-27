package com.pearemichael.syntax.plugin;

import java.io.IOException;

/**
 * Pure host-owned admission eligibility boundary. A positive result is advisory only:
 * it does not mutate the transaction journal or admit, install, enable, or execute code.
 */
public final class PluginHostAdmissionDecision {
 public enum Outcome { ELIGIBLE_FOR_EXPLICIT_HOST_DECISION, DENIED }
 public static final class Decision {
  public final Outcome outcome; public final String reason;
  private Decision(Outcome o,String r){outcome=o;reason=r;}
  public boolean isEligible(){return outcome==Outcome.ELIGIBLE_FOR_EXPLICIT_HOST_DECISION;}
 }
 private PluginHostAdmissionDecision(){}
 public static Decision evaluate(PluginInstallTransactionJournal.Transaction tx,
   PluginPackageStagingStore.StagedPackage staged,LocalPluginInstallConsentStore consents,
   boolean publisherCurrentlyTrusted,String supportedHostApiVersion,String currentCatalogueVersion){
  if(tx==null||staged==null||consents==null)return denied("Required host evidence is unavailable");
  if(tx.state!=PluginInstallTransactionJournal.State.CONSENTED
    &&tx.state!=PluginInstallTransactionJournal.State.ADMISSION_REVIEW_PENDING)
   return denied("Transaction is not at the consented review boundary");
  PluginInstallTransactionJournal.Binding b=tx.binding;
  if(!b.stagingId.equals(staged.stagingId)||!b.sha256.equals(staged.sha256)||b.sizeBytes!=staged.sizeBytes)
   return denied("Staged package does not match transaction binding");
  try{
   if(!staged.isIntact())return denied("Staged package integrity check failed");
   if(!consents.hasConsent(b.pluginId,b.publisherId,b.version,b.sha256))
    return denied("Exact package consent is absent or revoked");
  }catch(IOException|IllegalArgumentException failure){return denied("Staged package or consent evidence could not be verified");}
  if(!publisherCurrentlyTrusted)return denied("Publisher is not currently trusted");
  if(supportedHostApiVersion==null||!b.hostApiVersion.equals(supportedHostApiVersion))
   return denied("Host API version is unsupported");
  if(currentCatalogueVersion==null||!b.catalogueVersion.equals(currentCatalogueVersion))
   return denied("Capability catalogue version is not current");
  return new Decision(Outcome.ELIGIBLE_FOR_EXPLICIT_HOST_DECISION,
   "Evidence is eligible for a separate explicit host decision; no admission occurred");
 }
 private static Decision denied(String reason){return new Decision(Outcome.DENIED,reason);}
}
